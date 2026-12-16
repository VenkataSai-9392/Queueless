package com.queueless.service;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.queueless.dto.DepartmentResponse;
import com.queueless.dto.HourlyForecastResponse;
import com.queueless.entity.Department;
import com.queueless.repository.AppointmentRepository;
import com.queueless.repository.DepartmentRepository;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final AppointmentRepository appointmentRepository;
    private final AiWaitTimeService aiWaitTimeService;

    public DepartmentService(
            DepartmentRepository departmentRepository,
            AppointmentRepository appointmentRepository,
            AiWaitTimeService aiWaitTimeService) {
        this.departmentRepository = departmentRepository;
        this.appointmentRepository = appointmentRepository;
        this.aiWaitTimeService = aiWaitTimeService;
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> getDepartmentsByHospital(Long hospitalId, LocalDate date) {
        LocalDate targetDate = date != null ? date : LocalDate.now();

        return departmentRepository
                .findByHospital_IdAndActiveTrueOrderByDepartmentNameAsc(hospitalId)
                .stream()
                .map(department -> {
                    long waitingCount = appointmentRepository.countActiveInQueue(department.getId(), targetDate);
                    long completedCount = appointmentRepository.countCompletedInQueue(department.getId(), targetDate);
                    Integer servingToken = resolveCurrentServingToken(department.getId(), targetDate);

                    AiWaitTimeService.AiPrediction prediction = aiWaitTimeService.predictWaitTime(
                            department, waitingCount, completedCount, targetDate, "WAITING");

                    return new DepartmentResponse(
                            department.getId(),
                            hospitalId,
                            department.getHospital().getName(),
                            department.getHospital().getOrganizationType(),
                            department.getDepartmentName(),
                            department.getDescription(),
                            department.getAvgServiceMinutes(),
                            department.getActiveCounters(),
                            waitingCount,
                            servingToken,
                            prediction.estimatedMinutes(),
                            prediction.loadLevel(),
                            prediction.insight()
                    );
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<HourlyForecastResponse> getDepartmentForecast(Long departmentId, LocalDate date) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new NoSuchElementException("Department not found."));
        LocalDate targetDate = date != null ? date : LocalDate.now();
        long waitingCount = appointmentRepository.countActiveInQueue(departmentId, targetDate);
        return aiWaitTimeService.generateHourlyForecast(department, waitingCount, targetDate);
    }

    private Integer resolveCurrentServingToken(Long departmentId, LocalDate date) {
        Integer inProgress = appointmentRepository.findInProgressToken(departmentId, date);
        if (inProgress != null && inProgress > 0) {
            return inProgress;
        }
        Integer lastDone = appointmentRepository.findLastCompletedToken(departmentId, date);
        return lastDone != null ? lastDone : 0;
    }
}
