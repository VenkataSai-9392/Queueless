package com.queueless.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.queueless.dto.OrganizationResponse;
import com.queueless.entity.Department;
import com.queueless.entity.Hospital;
import com.queueless.repository.AppointmentRepository;
import com.queueless.repository.DepartmentRepository;
import com.queueless.repository.HospitalRepository;

@Service
public class HospitalService {

    private final HospitalRepository hospitalRepository;
    private final DepartmentRepository departmentRepository;
    private final AppointmentRepository appointmentRepository;
    private final AiWaitTimeService aiWaitTimeService;

    public HospitalService(
            HospitalRepository hospitalRepository,
            DepartmentRepository departmentRepository,
            AppointmentRepository appointmentRepository,
            AiWaitTimeService aiWaitTimeService) {
        this.hospitalRepository = hospitalRepository;
        this.departmentRepository = departmentRepository;
        this.appointmentRepository = appointmentRepository;
        this.aiWaitTimeService = aiWaitTimeService;
    }

    @Transactional(readOnly = true)
    public List<OrganizationResponse> getOrganizations(String type, String keyword) {
        List<Hospital> list;
        boolean hasType = type != null && !type.trim().isEmpty() && !"ALL".equalsIgnoreCase(type.trim());
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();

        if (hasType) {
            list = hospitalRepository.findByOrganizationTypeIgnoreCaseAndActiveTrueOrderByNameAsc(type.trim());
        } else {
            list = hospitalRepository.findByActiveTrueOrderByNameAsc();
        }

        if (hasKeyword) {
            String kw = keyword.trim().toLowerCase();
            list = list.stream()
                    .filter(h -> containsIgnoreCase(h.getName(), kw)
                            || containsIgnoreCase(h.getAddress(), kw)
                            || containsIgnoreCase(h.getCity(), kw)
                            || containsIgnoreCase(h.getDescription(), kw)
                            || containsIgnoreCase(h.getOrganizationType(), kw))
                    .toList();
        }

        LocalDate today = LocalDate.now();
        return list.stream().map(h -> toOrganizationResponse(h, today)).toList();
    }

    public List<OrganizationResponse> getAllHospitals() {
        return getOrganizations(null, null);
    }

    public List<OrganizationResponse> searchHospitals(String keyword) {
        return getOrganizations(null, keyword);
    }

    private OrganizationResponse toOrganizationResponse(Hospital hospital, LocalDate today) {
        long liveQueue = appointmentRepository.countActiveByHospitalAndDate(hospital.getId(), today);
        List<Department> depts = departmentRepository.findByHospital_IdAndActiveTrueOrderByDepartmentNameAsc(hospital.getId());

        int avgWait;
        String loadLevel;
        if (depts.isEmpty()) {
            double mult = aiWaitTimeService.getTimeOfDayMultiplier(
                    java.time.LocalTime.now().getHour(), hospital.getOrganizationType());
            avgWait = Math.max(3, (int) Math.round(liveQueue * hospital.getAvgServiceMinutes() * mult
                    / Math.max(1, hospital.getActiveCounters())));
            loadLevel = liveQueue >= 8 ? "HIGH" : (liveQueue >= 4 ? "MODERATE" : "LOW");
        } else {
            int sum = 0;
            for (Department d : depts) {
                long q = appointmentRepository.countActiveInQueue(d.getId(), today);
                long done = appointmentRepository.countCompletedInQueue(d.getId(), today);
                sum += aiWaitTimeService.predictWaitTime(d, q, done, today, "WAITING").estimatedMinutes();
            }
            avgWait = Math.max(2, Math.round((float) sum / depts.size()));
            loadLevel = avgWait >= 40 ? "PEAK" : (avgWait >= 24 ? "HIGH" : (avgWait >= 12 ? "MODERATE" : "LOW"));
        }

        return new OrganizationResponse(
                hospital.getId(),
                hospital.getName(),
                hospital.getOrganizationType(),
                hospital.getAddress(),
                hospital.getCity(),
                hospital.getContactNumber(),
                hospital.getEmail(),
                hospital.getDescription(),
                hospital.getOpeningHours(),
                hospital.getActiveCounters(),
                liveQueue,
                avgWait,
                loadLevel
        );
    }

    private boolean containsIgnoreCase(String value, String kw) {
        return value != null && value.toLowerCase().contains(kw);
    }
}
