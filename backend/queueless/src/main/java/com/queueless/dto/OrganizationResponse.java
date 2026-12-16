package com.queueless.dto;

public class OrganizationResponse {

    private final Long id;
    private final String name;
    private final String organizationType;
    private final String address;
    private final String city;
    private final String contactNumber;
    private final String email;
    private final String description;
    private final String openingHours;
    private final Integer activeCounters;
    private final long liveQueueCount;
    private final int aiEstimatedWaitMinutes;
    private final String loadLevel;

    public OrganizationResponse(
            Long id,
            String name,
            String organizationType,
            String address,
            String city,
            String contactNumber,
            String email,
            String description,
            String openingHours,
            Integer activeCounters,
            long liveQueueCount,
            int aiEstimatedWaitMinutes,
            String loadLevel) {
        this.id = id;
        this.name = name;
        this.organizationType = organizationType;
        this.address = address;
        this.city = city;
        this.contactNumber = contactNumber;
        this.email = email;
        this.description = description;
        this.openingHours = openingHours;
        this.activeCounters = activeCounters;
        this.liveQueueCount = liveQueueCount;
        this.aiEstimatedWaitMinutes = aiEstimatedWaitMinutes;
        this.loadLevel = loadLevel;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getOrganizationType() {
        return organizationType;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getEmail() {
        return email;
    }

    public String getDescription() {
        return description;
    }

    public String getOpeningHours() {
        return openingHours;
    }

    public Integer getActiveCounters() {
        return activeCounters;
    }

    public long getLiveQueueCount() {
        return liveQueueCount;
    }

    public int getAiEstimatedWaitMinutes() {
        return aiEstimatedWaitMinutes;
    }

    public String getLoadLevel() {
        return loadLevel;
    }
}
