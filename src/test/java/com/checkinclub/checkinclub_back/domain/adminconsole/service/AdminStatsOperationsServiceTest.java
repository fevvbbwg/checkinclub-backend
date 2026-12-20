package com.checkinclub.checkinclub_back.domain.adminconsole.service;

import com.checkinclub.checkinclub_back.domain.adminconsole.repository.AdminConsoleRecordRepository;
import com.checkinclub.checkinclub_back.domain.personal.checkin.repository.CheckInRepository;
import com.checkinclub.checkinclub_back.domain.personal.goal.enums.GoalStatus;
import com.checkinclub.checkinclub_back.domain.personal.goal.repository.GoalRepository;
import com.checkinclub.checkinclub_back.dto.response.AdminStatsOperationsResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminStatsOperationsServiceTest {

    private static final LocalDate FROM = LocalDate.of(2026, 1, 1);
    private static final LocalDate TO = LocalDate.of(2026, 1, 3);

    @Mock CheckInRepository checkins;
    @Mock GoalRepository goals;
    @Mock AdminConsoleRecordRepository records;

    @Test
    void aggregatesOnlyRecordedMetricsAndKeepsMissingHistoryUnavailable() {
        when(checkins.countCheckinsBetween(FROM, TO)).thenReturn(12L);
        when(checkins.countDistinctUsersByCheckinDateBetween(FROM, TO)).thenReturn(7L);
        when(checkins.countCheckinsAndUsersByDateBetween(FROM, TO)).thenReturn(List.of(
                new Object[]{FROM, 5L, 3L},
                new Object[]{TO, 7L, 4L}
        ));
        when(goals.countGoalCohortByStartDateBetween(FROM, TO)).thenReturn(List.of(
                new Object[]{FROM, 4L, 1L, 2L},
                new Object[]{TO, 2L, 1L, 0L}
        ));

        GoalRepository.GoalCompletedAtRow completion = mock(GoalRepository.GoalCompletedAtRow.class);
        when(completion.getCompletedAt()).thenReturn(LocalDateTime.of(2026, 1, 2, 10, 0));
        when(goals.findCompletionsBetween(FROM.atStartOfDay(), TO.plusDays(1).atStartOfDay()))
                .thenReturn(List.of(completion));
        when(goals.countByStatusAndCompletedAtGreaterThanEqualAndCompletedAtLessThan(
                GoalStatus.COMPLETED, FROM.atStartOfDay(), TO.plusDays(1).atStartOfDay())).thenReturn(3L);
        when(goals.countByStatusAndTargetDateBefore(GoalStatus.GOAL_ACTIVE, LocalDate.now(java.time.ZoneId.of("Asia/Seoul"))))
                .thenReturn(2L);

        List<AdminConsoleRecordRepository.AdminStatsRecordRow> reportRows = List.of(
                reportRow(FROM, "OPEN", "USER #9 신고", 9L),
                reportRow(FROM, "COMPLETED", "USER #9 신고", 9L),
                reportRow(TO, "IN_PROGRESS", "CHECKIN #9 신고", 9L));
        List<AdminConsoleRecordRepository.AdminStatsRecordRow> requestRows =
                List.of(requestRow(FROM.plusDays(1)));
        when(records.findStatsRows("REPORT", FROM.atStartOfDay(), TO.plusDays(1).atStartOfDay()))
                .thenReturn(reportRows);
        when(records.findStatsRows("USER_DATA_REQUEST", FROM.atStartOfDay(), TO.plusDays(1).atStartOfDay()))
                .thenReturn(requestRows);

        AdminStatsOperationsResponse result = new AdminStatsOperationsService(checkins, goals, records)
                .getOperations(FROM, TO);

        assertEquals(FROM, result.from());
        assertEquals(TO, result.to());
        assertEquals(12L, result.summary().checkins());
        assertEquals(7L, result.summary().activeMembers());
        assertEquals(6L, result.summary().goalsStarted());
        assertEquals(3L, result.summary().goalsCompleted());
        assertEquals(2L, result.summary().cohortGoalsCompleted());
        assertEquals(33.3, result.summary().cohortCompletionRate());
        assertEquals(2L, result.summary().pausedGoalsInCohort());
        assertEquals(2L, result.summary().overdueActiveGoals());
        assertEquals(3L, result.summary().reports());
        assertEquals(2L, result.summary().openReports());
        assertEquals(1L, result.summary().repeatedReportTargets());
        assertEquals(0L, result.summary().reportsWithResolutionTime());
        assertNull(result.summary().averageReportResolutionHours());
        assertEquals(1L, result.summary().dataRequests());
        assertEquals(3, result.dailyTrend().size());
        assertEquals(5L, result.dailyTrend().get(0).checkins());
        assertEquals(0L, result.dailyTrend().get(1).checkins());
        assertEquals(1L, result.dailyTrend().get(1).goalsCompleted());
        assertEquals(1L, result.dailyTrend().get(1).dataRequests());
        assertEquals(2, result.reportCategories().size());
        assertNull(result.lowParticipationCrews());
    }

    private AdminConsoleRecordRepository.AdminStatsRecordRow reportRow(
            LocalDate date, String status, String title, Long relatedId) {
        AdminConsoleRecordRepository.AdminStatsRecordRow row = mock(AdminConsoleRecordRepository.AdminStatsRecordRow.class);
        when(row.getCreatedAt()).thenReturn(date.atTime(12, 0));
        when(row.getStatus()).thenReturn(status);
        when(row.getTitle()).thenReturn(title);
        when(row.getRelatedId()).thenReturn(relatedId);
        return row;
    }

    private AdminConsoleRecordRepository.AdminStatsRecordRow requestRow(LocalDate date) {
        AdminConsoleRecordRepository.AdminStatsRecordRow row = mock(AdminConsoleRecordRepository.AdminStatsRecordRow.class);
        when(row.getCreatedAt()).thenReturn(date.atTime(12, 0));
        return row;
    }
}
