package com.checkinclub.checkinclub_back.domain.adminconsole.service;

import com.checkinclub.checkinclub_back.domain.adminconsole.entity.AdminConsoleRecord;
import com.checkinclub.checkinclub_back.domain.adminconsole.repository.AdminConsoleRecordRepository;
import com.checkinclub.checkinclub_back.domain.personal.action.entity.Action;
import com.checkinclub.checkinclub_back.domain.personal.action.repository.ActionRepository;
import com.checkinclub.checkinclub_back.domain.personal.checkin.entity.CheckIn;
import com.checkinclub.checkinclub_back.domain.personal.checkin.repository.CheckInRepository;
import com.checkinclub.checkinclub_back.domain.personal.goal.entity.Goal;
import com.checkinclub.checkinclub_back.domain.personal.goal.enums.GoalStatus;
import com.checkinclub.checkinclub_back.domain.personal.goal.enums.GoalType;
import com.checkinclub.checkinclub_back.domain.personal.goal.repository.GoalRepository;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AdminStatsOperationsIntegrationTest {

    @Autowired AdminStatsOperationsService operations;
    @Autowired UserRepository users;
    @Autowired GoalRepository goals;
    @Autowired ActionRepository actions;
    @Autowired CheckInRepository checkins;
    @Autowired AdminConsoleRecordRepository records;

    @Test
    void readsTheRealH2RepositoryQueriesAndLeavesUnstoredHistoryUnavailable() {
        LocalDate today = LocalDate.now(java.time.ZoneId.of("Asia/Seoul"));
        LocalDate from = today.minusDays(2);
        User user = users.saveAndFlush(User.builder()
                .username("stats-integration-user")
                .email("stats-integration-user@example.local")
                .passwordHash("test-only")
                .role("ROLE_USER")
                .status("ACTIVE")
                .nickname("통계 테스트")
                .build());

        Goal activeGoal = goals.saveAndFlush(Goal.builder()
                .user(user)
                .goalType(GoalType.TYPE_D)
                .title("통계 테스트 진행 목표")
                .startDate(from)
                .targetDate(today.minusDays(1))
                .status(GoalStatus.GOAL_ACTIVE)
                .build());
        goals.saveAndFlush(Goal.builder()
                .user(user)
                .goalType(GoalType.TYPE_C)
                .title("통계 테스트 완료 목표")
                .startDate(from)
                .targetDate(today)
                .status(GoalStatus.COMPLETED)
                .completedAt(today.atTime(12, 0))
                .build());

        Action action = actions.saveAndFlush(Action.builder()
                .goal(activeGoal)
                .user(user)
                .title("통계 테스트 행동")
                .build());
        checkins.saveAndFlush(CheckIn.builder()
                .action(action)
                .user(user)
                .checkinDate(today)
                .build());

        AdminConsoleRecord report = new AdminConsoleRecord();
        report.setRecordType("REPORT");
        report.setTitle("USER #23 신고");
        report.setStatus("OPEN");
        report.setPriority("NORMAL");
        report.setRelatedId(23L);
        records.saveAndFlush(report);

        AdminConsoleRecord dataRequest = new AdminConsoleRecord();
        dataRequest.setRecordType("USER_DATA_REQUEST");
        dataRequest.setTitle("EXPORT 요청");
        dataRequest.setStatus("OPEN");
        dataRequest.setPriority("NORMAL");
        dataRequest.setRelatedId(user.getId());
        records.saveAndFlush(dataRequest);

        var result = operations.getOperations(from, today);

        assertEquals(1L, result.summary().checkins());
        assertEquals(1L, result.summary().activeMembers());
        assertEquals(2L, result.summary().goalsStarted());
        assertEquals(1L, result.summary().cohortGoalsCompleted());
        assertEquals(1L, result.summary().goalsCompleted());
        assertEquals(50.0, result.summary().cohortCompletionRate());
        assertEquals(1L, result.summary().overdueActiveGoals());
        assertEquals(1L, result.summary().reports());
        assertEquals(1L, result.summary().openReports());
        assertEquals(1L, result.summary().dataRequests());
        assertEquals(1L, result.dailyTrend().get(2).checkins());
        assertEquals(1L, result.dailyTrend().get(2).goalsCompleted());
        assertEquals("USER", result.reportCategories().get(0).type());
        assertNull(result.summary().averageReportResolutionHours());
        assertNull(result.lowParticipationCrews());
    }
}
