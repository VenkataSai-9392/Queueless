package com.queueless.dto;

public class DepartmentResponse {

    private final Long id;
    private final Long hospitalId;
    private final String organizationName;
    private final String organizationType;
    private final String departmentName;
    private final String description;
    private final Integer avgServiceMinutes;
    private final Integer activeCounters;
    private final long currentWaitingCount;
    private final Integer currentServingToken;
    private final int aiEstimatedWaitMinutes;
    private final String loadLevel;
    private final String aiReason;

    public DepartmentResponse(
            Long id,
            Long hospitalId,
            String organizationName,
            String organizationType,
            String departmentName,
            String description,
            Integer avgServiceMinutes,
            Integer activeCounters,
            long currentWaitingCount,
            Integer currentServingToken,
            int aiEstimatedWaitMinutes,
            String loadLevel,
            String aiReason) {
        this.id = id;
        this.hospitalId = hospitalId;
        this.organizationName = organizationName;
        this.organizationType = organizationType;
        this.departmentName = departmentName;
        this.description = description;
        this.avgServiceMinutes = avgServiceMinutes;
        this.activeCounters = activeCounters;
        this.currentWaitingCount = currentWaitingCount;
        this.currentServingToken = currentServingToken;
        this.aiEstimatedWaitMinutes = aiEstimatedWaitMinutes;
        this.loadLevel = loadLevel;
        this.aiReason = aiReason;
    }

    public Long getId() {
        return id;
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

    public String getDepartmentName() {
        return departmentName;
    }

    public String getDescription() {
        return description;
    }

    public Integer getAvgServiceMinutes() {
        return avgServiceMinutes;
    }

    public Integer getActiveCounters() {
        return activeCounters;
    }

    public long getCurrentWaitingCount() {
        return currentWaitingCount;
    }

    public Integer getCurrentServingToken() {
        return currentServingToken;
    }

    public int getAiEstimatedWaitMinutes() {
        return aiEstimatedWaitMinutes;
    }

    public String getLoadLevel() {
        return loadLevel;
    }

    public String getAiReason() {
        return aiReason;
    }
}
