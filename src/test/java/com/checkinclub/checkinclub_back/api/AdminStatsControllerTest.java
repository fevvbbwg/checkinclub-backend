package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.adminconsole.repository.AdminConsoleRecordRepository;
import com.checkinclub.checkinclub_back.domain.adminconsole.service.AdminStatsOperationsService;
import com.checkinclub.checkinclub_back.domain.personal.checkin.repository.CheckInRepository;
import com.checkinclub.checkinclub_back.domain.personal.goal.repository.GoalRepository;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import com.checkinclub.checkinclub_back.domain.social.crew.repository.CrewRepository;
import com.checkinclub.checkinclub_back.dto.response.AdminStatsOperationsResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminStatsControllerTest {

    @Mock UserRepository users;
    @Mock CheckInRepository checkins;
    @Mock CrewRepository crews;
    @Mock GoalRepository goals;
    @Mock AdminConsoleRecordRepository records;
    @Mock AdminStatsOperationsService operations;
    @InjectMocks AdminStatsController controller;

    @Test
    void acceptsExactlyNinetyDaysAndReturnsTheServiceData() {
        LocalDate to = LocalDate.now(ZoneId.of("Asia/Seoul"));
        LocalDate from = to.minusDays(89);
        var expected = new AdminStatsOperationsResponse(from, to,
                new AdminStatsOperationsResponse.Summary(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, null, 0),
                List.of(), null, List.of());
        when(operations.getOperations(from, to)).thenReturn(expected);

        var response = controller.operations(from, to);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody().getData());
        verify(operations).getOperations(from, to);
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
        verifyNoInteractions(operations);
    }

    @Test
    void rejectsFutureEndDate() {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
        ResponseStatusException future = assertThrows(ResponseStatusException.class,
                () -> controller.operations(today, today.plusDays(1)));
        assertEquals(HttpStatus.BAD_REQUEST, future.getStatusCode());
        verifyNoInteractions(operations);
    }
}
