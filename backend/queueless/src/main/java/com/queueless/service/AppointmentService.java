package com.queueless.service;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.queueless.dto.AppointmentRequest;
import com.queueless.dto.AppointmentResponse;
import com.queueless.entity.Appointment;
import com.queueless.entity.Department;
import com.queueless.entity.User;
import com.queueless.repository.AppointmentRepository;
import com.queueless.repository.DepartmentRepository;
import com.queueless.repository.UserRepository;

@Service
public class AppointmentService {

    private static final List<String> ACTIVE_STATUSES = List.of("WAITING", "IN_PROGRESS");

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final AiWaitTimeService aiWaitTimeService;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            UserRepository userRepository,
            DepartmentRepository departmentRepository,
            AiWaitTimeService aiWaitTimeService) {
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.aiWaitTimeService = aiWaitTimeService;
    }

    @Transactional
    public AppointmentResponse bookAppointment(AppointmentRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new NoSuchElementException("User not found."));

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new NoSuchElementException("Department not found."));

        if (!department.isActive()) {
            throw new IllegalStateException("Selected department is currently inactive.");
        }

        LocalDate date = request.getAppointmentDate();

        boolean alreadyBooked = appointmentRepository.existsByUser_IdAndDepartment_IdAndAppointmentDateAndStatusIn(
                user.getId(), department.getId(), date, ACTIVE_STATUSES);
        if (alreadyBooked) {
            throw new IllegalStateException(
                    "You already have an active token for " + department.getDepartmentName() + " on " + date + ".");
        }

        Integer lastTokenRaw = appointmentRepository.findLastToken(department.getId(), date);
        int nextToken = (lastTokenRaw == null ? 0 : lastTokenRaw) + 1;

        long activeAhead = appointmentRepository.countActiveInQueue(department.getId(), date);
        long completedToday = appointmentRepository.countCompletedInQueue(department.getId(), date);

        AiWaitTimeService.AiPrediction prediction = aiWaitTimeService.predictWaitTime(
                department, activeAhead, completedToday, date, "WAITING");

        Appointment appointment = new Appointment();
        appointment.setUser(user);
        appointment.setDepartment(department);
        appointment.setAppointmentDate(date);
        appointment.setTokenNumber(nextToken);
        appointment.setStatus("WAITING");
        appointment.setPeopleAheadAtBooking((int) activeAhead);
        appointment.setEstimatedWaitMinutes(prediction.estimatedMinutes());

        Appointment saved = appointmentRepository.save(appointment);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getUserAppointments(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new NoSuchElementException("User not found.");
        }

        return appointmentRepository.findByUser_IdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AppointmentResponse getLiveAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new NoSuchElementException("Appointment not found."));
        return toResponse(appointment);
    }

    @Transactional
    public AppointmentResponse cancelAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new NoSuchElementException("Appointment not found."));

        if ("COMPLETED".equalsIgnoreCase(appointment.getStatus())) {
            throw new IllegalStateException("Completed appointments cannot be cancelled.");
        }
        if ("CANCELLED".equalsIgnoreCase(appointment.getStatus())) {
            throw new IllegalStateException("Appointment is already cancelled.");
        }

        appointment.setStatus("CANCELLED");
        appointment.setEstimatedWaitMinutes(0);
        Appointment saved = appointmentRepository.save(appointment);
        return toResponse(saved);
    }

    /**
     * Advances the live queue for a department on a date: completes the current IN_PROGRESS
     * (or earliest WAITING) token and moves the next WAITING token to IN_PROGRESS.
     * Used by staff desks and live AI queue tracking simulations.
     */
    @Transactional
    public AppointmentResponse advanceDepartmentQueue(Long departmentId, LocalDate date) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new NoSuchElementException("Department not found."));

        LocalDate targetDate = date != null ? date : LocalDate.now();
        List<Appointment> activeQueue = appointmentRepository
                .findByDepartment_IdAndAppointmentDateAndStatusInOrderByTokenNumberAsc(
                        departmentId, targetDate, ACTIVE_STATUSES);

        if (activeQueue.isEmpty()) {
            throw new IllegalStateException("No active tokens left in " + department.getDepartmentName() + " queue.");
        }

        Appointment current = activeQueue.stream()
                .filter(a -> "IN_PROGRESS".equalsIgnoreCase(a.getStatus()))
                .findFirst()
                .orElse(activeQueue.get(0));

        current.setStatus("COMPLETED");
        current.setEstimatedWaitMinutes(0);
        appointmentRepository.save(current);

        // Move next waiting token to IN_PROGRESS
        Appointment nextInLine = activeQueue.stream()
                .filter(a -> !a.getId().equals(current.getId()) && "WAITING".equalsIgnoreCase(a.getStatus()))
                .findFirst()
                .orElse(null);

        if (nextInLine != null) {
            nextInLine.setStatus("IN_PROGRESS");
            nextInLine.setEstimatedWaitMinutes(1);
            appointmentRepository.save(nextInLine);
            return toResponse(nextInLine);
        }

        return toResponse(current);
    }

    private AppointmentResponse toResponse(Appointment appointment) {
        Department dept = appointment.getDepartment();
        LocalDate date = appointment.getAppointmentDate();
        String status = appointment.getStatus();

        long peopleAhead = 0;
        if ("WAITING".equalsIgnoreCase(status)) {
            peopleAhead = appointmentRepository.countPeopleAhead(
                    dept.getId(), date, appointment.getTokenNumber());
        }

        long completedToday = appointmentRepository.countCompletedInQueue(dept.getId(), date);
        Integer servingToken = resolveCurrentServingToken(dept.getId(), date);

        AiWaitTimeService.AiPrediction prediction = aiWaitTimeService.predictWaitTime(
                dept, peopleAhead, completedToday, date, status);

        int progressPercent = computeProgressPercent(appointment, peopleAhead, status);

        return new AppointmentResponse(
                appointment.getId(),
                appointment.getTokenNumber(),
                dept.getId(),
                dept.getDepartmentName(),
                dept.getHospital().getId(),
                dept.getHospital().getName(),
                dept.getHospital().getOrganizationType(),
                date,
                status,
                servingToken,
                peopleAhead,
                prediction.estimatedMinutes(),
                prediction.estimatedTurnTime(),
                progressPercent,
                prediction.loadLevel(),
                prediction.trend(),
                prediction.insight(),
                appointment.getCreatedAt()
        );
    }

    private Integer resolveCurrentServingToken(Long departmentId, LocalDate date) {
        Integer inProgress = appointmentRepository.findInProgressToken(departmentId, date);
        if (inProgress != null && inProgress > 0) {
            return inProgress;
        }
        Integer lastDone = appointmentRepository.findLastCompletedToken(departmentId, date);
        return lastDone != null ? lastDone : 0;
    }

    private int computeProgressPercent(Appointment appointment, long peopleAhead, String status) {
        if ("COMPLETED".equalsIgnoreCase(status)) {
            return 100;
        }
        if ("CANCELLED".equalsIgnoreCase(status)) {
            return 0;
        }
        if ("IN_PROGRESS".equalsIgnoreCase(status)) {
            return 95;
        }
        Integer initialAhead = appointment.getPeopleAheadAtBooking();
        if (initialAhead == null || initialAhead <= 0) {
            return peopleAhead == 0 ? 85 : 20;
        }
        double completedRatio = (double) Math.max(0, initialAhead - peopleAhead) / initialAhead;
        return Math.min(90, Math.max(15, (int) Math.round(15 + completedRatio * 75)));
    }
}
