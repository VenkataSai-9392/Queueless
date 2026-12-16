package com.queueless.dto;

public class HourlyForecastResponse {

    private final String hourLabel;
    private final int hourOfDay;
    private final int predictedWaitMinutes;
    private final String loadLevel;
    private final String recommendation;

    public HourlyForecastResponse(
            String hourLabel,
            int hourOfDay,
            int predictedWaitMinutes,
            String loadLevel,
            String recommendation) {
        this.hourLabel = hourLabel;
        this.hourOfDay = hourOfDay;
        this.predictedWaitMinutes = predictedWaitMinutes;
        this.loadLevel = loadLevel;
        this.recommendation = recommendation;
    }

    public String getHourLabel() {
        return hourLabel;
    }

    public int getHourOfDay() {
        return hourOfDay;
    }

    public int getPredictedWaitMinutes() {
        return predictedWaitMinutes;
    }

    public String getLoadLevel() {
        return loadLevel;
    }

    public String getRecommendation() {
        return recommendation;
    }
}
