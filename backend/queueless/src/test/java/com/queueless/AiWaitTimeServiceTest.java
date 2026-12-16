package com.queueless;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.queueless.dto.HourlyForecastResponse;
import com.queueless.entity.Department;
import com.queueless.entity.Hospital;
import com.queueless.service.AiWaitTimeService;

class AiWaitTimeServiceTest {

    private final AiWaitTimeService aiService = new AiWaitTimeService("");

    private Department createDepartment(int avgMinutes, int counters, String orgType) {
        Hospital h = new Hospital();
        h.setId(1L);
        h.setName("Test Org");
        h.setOrganizationType(orgType);

        Department d = new Department();
        d.setId(10L);
        d.setHospital(h);
        d.setDepartmentName("General Desk");
        d.setAvgServiceMinutes(avgMinutes);
        d.setActiveCounters(counters);
        return d;
    }

    @Test
    void waitTimeIncreasesWhenMorePeopleAreAhead() {
        Department dept = createDepartment(10, 2, "HOSPITAL");
        LocalDate today = LocalDate.now();

        int waitShort = aiService.predictWaitTime(dept, 1, 0, today, "WAITING").estimatedMinutes();
        int waitLong = aiService.predictWaitTime(dept, 6, 0, today, "WAITING").estimatedMinutes();

        assertTrue(waitLong > waitShort, "Longer queue should yield higher AI wait estimate");
    }

    @Test
    void moreActiveCountersReducesWaitTime() {
        Department oneCounter = createDepartment(12, 1, "BANK");
        Department threeCounters = createDepartment(12, 3, "BANK");
        LocalDate today = LocalDate.now();

        int waitOne = aiService.predictWaitTime(oneCounter, 5, 0, today, "WAITING").estimatedMinutes();
        int waitThree = aiService.predictWaitTime(threeCounters, 5, 0, today, "WAITING").estimatedMinutes();

        assertTrue(waitThree < waitOne, "More active counters should lower wait time");
    }

    @Test
    void completedAndCancelledAppointmentsHaveZeroWait() {
        Department dept = createDepartment(10, 2, "CLINIC");
        LocalDate today = LocalDate.now();

        assertEquals(0, aiService.predictWaitTime(dept, 3, 2, today, "COMPLETED").estimatedMinutes());
        assertEquals(0, aiService.predictWaitTime(dept, 3, 2, today, "CANCELLED").estimatedMinutes());
    }

    @Test
    void hourlyForecastGeneratesSixSlotsWithBestTime() {
        Department dept = createDepartment(10, 2, "GOVERNMENT");
        List<HourlyForecastResponse> forecast = aiService.generateHourlyForecast(dept, 4, LocalDate.now());

        assertEquals(6, forecast.size());
        assertTrue(forecast.stream().anyMatch(slot -> "Best Time".equals(slot.getRecommendation())));
    }
}
