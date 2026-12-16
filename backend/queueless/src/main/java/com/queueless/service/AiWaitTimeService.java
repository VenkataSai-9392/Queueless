package com.queueless.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.queueless.dto.HourlyForecastResponse;
import com.queueless.entity.Department;

/**
 * AI-powered dynamic wait-time predictor.
 * Combines queue depth, active counter parallelism, adaptive throughput pace,
 * congestion non-linearity, and organization/time-of-day demand curves.
 * Optionally delegates to the external Python ai-service when reachable.
 */
@Service
public class AiWaitTimeService {

    private static final DateTimeFormatter TURN_TIME_FORMAT =
            DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

    private final String aiServiceUrl;
    private final HttpClient httpClient;
    private volatile Instant lastRemoteFailure = Instant.EPOCH;

    public AiWaitTimeService(@Value("${queueless.ai-service.url:http://localhost:5001}") String aiServiceUrl) {
        this.aiServiceUrl = aiServiceUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(180))
                .build();
    }

    public record AiPrediction(
            int estimatedMinutes,
            String loadLevel,
            String trend,
            String insight,
            String estimatedTurnTime
    ) {}

    public AiPrediction predictWaitTime(
            Department department,
            long peopleAhead,
            long completedToday,
            LocalDate appointmentDate,
            String status) {

        if ("COMPLETED".equalsIgnoreCase(status)) {
            return new AiPrediction(0, "LOW", "STEADY", "Appointment completed.", "Completed");
        }
        if ("CANCELLED".equalsIgnoreCase(status)) {
            return new AiPrediction(0, "LOW", "STEADY", "Appointment cancelled.", "Cancelled");
        }

        int baseService = department.getAvgServiceMinutes();
        int counters = Math.max(1, department.getActiveCounters());
        String orgType = department.getHospital() != null
                ? department.getHospital().getOrganizationType()
                : "HOSPITAL";

        int hour = LocalTime.now().getHour();
        boolean isToday = appointmentDate == null || !appointmentDate.isAfter(LocalDate.now());
        if (!isToday) {
            // Forecast baseline mid-morning arrival for future dates
            hour = 10;
        }

        Integer remoteEstimate = tryExternalAiService(
                peopleAhead, baseService, counters, hour, completedToday, orgType);

        double timeFactor = getTimeOfDayMultiplier(hour, orgType);
        double adaptiveFactor = computeAdaptiveThroughputFactor(completedToday, peopleAhead);
        double congestionFactor = 1.0 + Math.min(0.30, peopleAhead * 0.025);
        double counterEfficiency = counters == 1 ? 1.0 : counters * 0.92;
        double effectivePerPerson = (baseService * timeFactor * adaptiveFactor) / counterEfficiency;

        int predictedMinutes;
        if (remoteEstimate != null) {
            predictedMinutes = remoteEstimate;
        } else if ("IN_PROGRESS".equalsIgnoreCase(status)) {
            predictedMinutes = Math.max(1, (int) Math.round(baseService * 0.35));
        } else if (peopleAhead <= 0) {
            predictedMinutes = Math.max(2, (int) Math.round(effectivePerPerson * 0.45));
        } else {
            predictedMinutes = Math.max(2,
                    (int) Math.round(peopleAhead * effectivePerPerson * congestionFactor));
        }

        String loadLevel = determineLoadLevel(peopleAhead, predictedMinutes);
        String trend = determineTrend(completedToday, peopleAhead, timeFactor);
        String turnTime = isToday
                ? LocalTime.now().plusMinutes(predictedMinutes).format(TURN_TIME_FORMAT)
                : "Booked for " + appointmentDate;

        String insight = buildInsight(
                counters, peopleAhead, effectivePerPerson, timeFactor, completedToday, orgType);

        return new AiPrediction(predictedMinutes, loadLevel, trend, insight, turnTime);
    }

    public List<HourlyForecastResponse> generateHourlyForecast(
            Department department,
            long currentQueueCount,
            LocalDate date) {

        int baseService = department.getAvgServiceMinutes();
        int counters = Math.max(1, department.getActiveCounters());
        String orgType = department.getHospital() != null
                ? department.getHospital().getOrganizationType()
                : "HOSPITAL";

        boolean isToday = date == null || !date.isAfter(LocalDate.now());
        int startHour = isToday ? Math.max(8, Math.min(16, LocalTime.now().getHour())) : 9;

        List<HourlyForecastResponse> slots = new ArrayList<>();
        int minWait = Integer.MAX_VALUE;
        int[] waits = new int[6];

        for (int i = 0; i < 6; i++) {
            int hour = (startHour + i) % 24;
            double mult = getTimeOfDayMultiplier(hour, orgType);
            // Model queue elasticity across hours relative to current traffic
            long projectedQueue = isToday && i == 0
                    ? currentQueueCount
                    : Math.max(1, Math.round((currentQueueCount + 2) * mult * 0.85));

            double effPerPerson = (baseService * mult) / (counters == 1 ? 1.0 : counters * 0.92);
            int wait = Math.max(3, (int) Math.round(projectedQueue * effPerPerson));
            waits[i] = wait;
            if (wait < minWait) {
                minWait = wait;
            }
        }

        for (int i = 0; i < 6; i++) {
            int hour = (startHour + i) % 24;
            int wait = waits[i];
            String level = determineLoadLevel(Math.round(wait / Math.max(1.0, baseService)), wait);
            String rec;
            if (wait == minWait) {
                rec = "Best Time";
            } else if ("HIGH".equals(level) || "PEAK".equals(level)) {
                rec = "Peak Rush";
            } else {
                rec = "Moderate";
            }
            slots.add(new HourlyForecastResponse(
                    formatHourLabel(hour),
                    hour,
                    wait,
                    level,
                    rec
            ));
        }

        return slots;
    }

    public double getTimeOfDayMultiplier(int hour, String orgType) {
        boolean isGovtOrBank = "BANK".equalsIgnoreCase(orgType) || "GOVERNMENT".equalsIgnoreCase(orgType);

        if (hour >= 9 && hour <= 12) {
            return isGovtOrBank ? 1.28 : 1.20;
        }
        if (hour == 13 || hour == 14) {
            return isGovtOrBank ? 1.22 : 1.12;
        }
        if (hour >= 16 && hour <= 18) {
            return isGovtOrBank ? 1.10 : 1.18;
        }
        if (hour < 9 || hour >= 19) {
            return 0.82;
        }
        return 1.0;
    }

    private double computeAdaptiveThroughputFactor(long completedToday, long peopleAhead) {
        // As counters clear tokens today, EMA nudges pace faster when throughput is proven
        if (completedToday >= 5) {
            return 0.90;
        }
        if (completedToday >= 2) {
            return 0.95;
        }
        if (peopleAhead >= 8) {
            return 1.08;
        }
        return 1.0;
    }

    private String determineLoadLevel(long peopleAhead, int predictedMinutes) {
        if (predictedMinutes >= 45 || peopleAhead >= 7) {
            return "PEAK";
        }
        if (predictedMinutes >= 25 || peopleAhead >= 4) {
            return "HIGH";
        }
        if (predictedMinutes >= 12 || peopleAhead >= 2) {
            return "MODERATE";
        }
        return "LOW";
    }

    private String determineTrend(long completedToday, long peopleAhead, double timeFactor) {
        if (completedToday >= 3 && peopleAhead <= 3) {
            return "SPEEDING_UP";
        }
        if (timeFactor >= 1.20 || peopleAhead >= 5) {
            return "HIGH_DEMAND";
        }
        return "STEADY";
    }

    private String buildInsight(
            int counters,
            long peopleAhead,
            double effectivePerPerson,
            double timeFactor,
            long completedToday,
            String orgType) {

        String pace = String.format(Locale.ENGLISH, "~%.1f min/token", effectivePerPerson);
        String rushNote = timeFactor >= 1.18
                ? "Peak-hour demand"
                : (timeFactor <= 0.90 ? "Off-peak fast lane" : "Normal traffic");
        String throughputNote = completedToday > 0
                ? String.format(" • %d served today", completedToday)
                : "";
        return String.format(
                "%d active %s • %s • %s (%s)%s",
                counters,
                counters == 1 ? "counter" : "counters",
                rushNote,
                pace,
                formatOrgLabel(orgType),
                throughputNote
        );
    }

    private String formatOrgLabel(String orgType) {
        if (orgType == null) return "Organization";
        return switch (orgType.toUpperCase(Locale.ENGLISH)) {
            case "HOSPITAL" -> "Hospital OPD";
            case "CLINIC" -> "Clinic";
            case "BANK" -> "Bank Desk";
            case "GOVERNMENT" -> "Civic Desk";
            case "SERVICE_CENTRE" -> "Service Hub";
            default -> "Organization";
        };
    }

    private String formatHourLabel(int hour) {
        int display = hour % 12 == 0 ? 12 : hour % 12;
        String suffix = hour < 12 ? "AM" : "PM";
        return display + " " + suffix;
    }

    private Integer tryExternalAiService(
            long peopleAhead,
            int baseService,
            int counters,
            int hour,
            long completedToday,
            String orgType) {

        if (aiServiceUrl == null || aiServiceUrl.isBlank()) {
            return null;
        }
        // Back off for 30 seconds after a connection failure so UI stays instant
        if (Instant.now().isBefore(lastRemoteFailure.plusSeconds(30))) {
            return null;
        }

        try {
            String payload = String.format(
                    Locale.ENGLISH,
                    "{\"peopleAhead\":%d,\"avgServiceMinutes\":%d,\"activeCounters\":%d,\"hourOfDay\":%d,\"completedToday\":%d,\"organizationType\":\"%s\"}",
                    peopleAhead, baseService, counters, hour, completedToday, orgType
            );

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(aiServiceUrl + "/predict"))
                    .timeout(Duration.ofMillis(280))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() == 200 && resp.body() != null) {
                String body = resp.body();
                int idx = body.indexOf("\"estimatedMinutes\"");
                if (idx >= 0) {
                    String tail = body.substring(idx).replaceAll("[^0-9]", " ").trim();
                    if (!tail.isEmpty()) {
                        String firstNum = tail.split("\\s+")[0];
                        return Math.max(1, Integer.parseInt(firstNum));
                    }
                }
            }
        } catch (Exception ignored) {
            lastRemoteFailure = Instant.now();
        }
        return null;
    }
}
