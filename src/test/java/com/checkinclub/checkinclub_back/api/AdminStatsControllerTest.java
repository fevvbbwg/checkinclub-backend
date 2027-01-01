package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.adminconsole.repository.AdminConsoleRecordRepository;
import com.checkinclub.checkinclub_back.domain.adminconsole.service.AdminOperationsStatsService;
import com.checkinclub.checkinclub_back.domain.social.crew.repository.CrewRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminStatsControllerTest {

    @Mock CrewRepository crews;
    @Mock AdminConsoleRecordRepository records;
    @Mock JdbcTemplate jdbc;
    @Mock AdminOperationsStatsService operationsStats;
    @InjectMocks AdminStatsController controller;

    @Test
    void acceptsExactlyNinetyDaysAndReturnsTheServiceData() {
        LocalDate to = LocalDate.now(ZoneId.of("Asia/Seoul"));
        LocalDate from = to.minusDays(89);
        Map<String, Object> expected = Map.of(
                "summary", Map.of("checkins", 1L),
                "dailyTrend", List.of()
        );
        when(operationsStats.operations(from, to)).thenReturn(expected);

        var response = controller.operations(from, to);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody().getData());
        verify(operationsStats).operations(from, to);
    }

    @Test
    void dailyCheckinResponseUsesPersistedOperationsData() {
        LocalDate from = LocalDate.of(2026, 12, 1);
        LocalDate to = from.plusDays(1);
        List<Map<String, Object>> dailyTrend = List.of(Map.of("date", from.toString(), "checkins", 3L));
        when(operationsStats.operations(from, to)).thenReturn(Map.of(
                "summary", Map.of("checkins", 3L),
                "dailyTrend", dailyTrend
        ));

        var response = controller.dailyCheckins(from, to);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(from.toString(), response.getBody().getData().get("from"));
        assertEquals(to.toString(), response.getBody().getData().get("to"));
        assertEquals(3L, response.getBody().getData().get("totalCheckins"));
        assertEquals(dailyTrend, response.getBody().getData().get("dailyTrend"));
        verify(operationsStats).operations(from, to);
    }

    @Test
    void rejectsReversedDatesAndRangesLongerThanNinetyDays() {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));

        ResponseStatusException reversed = assertThrows(ResponseStatusException.class,
                () -> controller.operations(today, today.minusDays(1)));
        assertEquals(HttpStatus.BAD_REQUEST, reversed.getStatusCode());

        ResponseStatusException tooLong = assertThrows(ResponseStatusException.class,
                () -> controller.operations(today.minusDays(90), today));
        assertEquals(HttpStatus.BAD_REQUEST, tooLong.getStatusCode());
        verifyNoInteractions(operationsStats);
    }

    @Test
    void rejectsFutureEndDate() {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
        ResponseStatusException future = assertThrows(ResponseStatusException.class,
                () -> controller.operations(today, today.plusDays(1)));
        assertEquals(HttpStatus.BAD_REQUEST, future.getStatusCode());
        verifyNoInteractions(operationsStats);
    }
}
