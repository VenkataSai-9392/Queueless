package com.queueless.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class AppointmentResponse {

    private final Long appointmentId;
    private final Integer tokenNumber;
    private final Long departmentId;
    private final String departmentName;
    private final Long hospitalId;
    private final String organizationName;
    private final String organizationType;
    private final LocalDate appointmentDate;
    private final String status;
    private final Integer currentServingToken;
    private final long peopleAhead;
    private final int aiEstimatedWaitMinutes;
    private final String estimatedTurnTime;
    private final int queueProgressPercent;
    private final String loadLevel;
    private final String aiTrend;
    private final String aiInsight;
    private final LocalDateTime createdAt;

    public AppointmentResponse(
            Long appointmentId,
            Integer tokenNumber,
            Long departmentId,
            String departmentName,
            Long hospitalId,
            String organizationName,
            String organizationType,
            LocalDate appointmentDate,
            String status,
            Integer currentServingToken,
            long peopleAhead,
            int aiEstimatedWaitMinutes,
            String estimatedTurnTime,
            int queueProgressPercent,
            String loadLevel,
            String aiTrend,
            String aiInsight,
            LocalDateTime createdAt) {
        this.appointmentId = appointmentId;
        this.tokenNumber = tokenNumber;
        this.departmentId = departmentId;
        this.departmentName = departmentName;
        this.hospitalId = hospitalId;
        this.organizationName = organizationName;
        this.organizationType = organizationType;
        this.appointmentDate = appointmentDate;
        this.status = status;
        this.currentServingToken = currentServingToken;
        this.peopleAhead = peopleAhead;
        this.aiEstimatedWaitMinutes = aiEstimatedWaitMinutes;
        this.estimatedTurnTime = estimatedTurnTime;
        this.queueProgressPercent = queueProgressPercent;
        this.loadLevel = loadLevel;
        this.aiTrend = aiTrend;
        this.aiInsight = aiInsight;
        this.createdAt = createdAt;
    }

    public Long getAppointmentId() {
        return appointmentId;
    }

    public Integer getTokenNumber() {
        return tokenNumber;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public Long getHospitalId() {
        return hospitalId;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public String getOrganizationType() {
        return organizationType;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public String getStatus() {
        return status;
    }

    public Integer getCurrentServingToken() {
        return currentServingToken;
    }

    public long getPeopleAhead() {
        return peopleAhead;
    }

    public int getAiEstimatedWaitMinutes() {
        return aiEstimatedWaitMinutes;
    }

    public String getEstimatedTurnTime() {
        return estimatedTurnTime;
    }

    public int getQueueProgressPercent() {
        return queueProgressPercent;
    }

    public String getLoadLevel() {
        return loadLevel;
    }

    public String getAiTrend() {
        return aiTrend;
    }

    public String getAiInsight() {
        return aiInsight;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
