package com.checkinclub.checkinclub_back.domain.personal.calendar.service;

import com.checkinclub.checkinclub_back.domain.personal.goal.entity.Goal;
import com.checkinclub.checkinclub_back.domain.personal.calendar.entity.CalendarConnection;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;

class CalendarScheduleValidationTest {
    private final LocalDate tomorrow = LocalDate.now(CalendarSummarizer.SEOUL).plusDays(1);
    private final Goal goal = Goal.builder().startDate(tomorrow).targetDate(tomorrow.plusDays(7)).build();

    @Test void acceptsFutureTimeInsideGoalPeriod() {
        assertDoesNotThrow(() -> CalendarScheduleService.validatePeriod(instant(tomorrow, 9), instant(tomorrow, 10), goal));
    }
    @Test void rejectsSleepHoursAndReverseIntervals() {
        assertThrows(ResponseStatusException.class, () -> CalendarScheduleService.validatePeriod(
                instant(tomorrow, 6), instant(tomorrow, 8), goal));
        assertThrows(ResponseStatusException.class, () -> CalendarScheduleService.validatePeriod(
                instant(tomorrow, 10), instant(tomorrow, 9), goal));
    }
    @Test void rejectsTimeOutsideGoalPeriod() {
        assertThrows(ResponseStatusException.class, () -> CalendarScheduleService.validatePeriod(
                instant(tomorrow.plusDays(8), 9), instant(tomorrow.plusDays(8), 10), goal));
    }
    @Test void sameAccountKeepsExportIdentityWhileRotatingTokenVersion() {
        CalendarConnection connection = CalendarConnection.builder().build();
        connection.connect("google-1", "one@example.test", "token-1", true);
        String account = connection.getAccountVersion();
        String token = connection.getConnectionVersion();
        connection.connect("google-1", "one@example.test", "token-2", true);
        assertEquals(account, connection.getAccountVersion());
        assertNotEquals(token, connection.getConnectionVersion());
        connection.connect("google-2", "two@example.test", "token-3", true);
        assertNotEquals(account, connection.getAccountVersion());
        assertFalse(connection.isAutoRegisterEnabled());
    }
    private Instant instant(LocalDate date, int hour) {
        return date.atTime(hour, 0).atZone(CalendarSummarizer.SEOUL).toInstant();
    }
}
