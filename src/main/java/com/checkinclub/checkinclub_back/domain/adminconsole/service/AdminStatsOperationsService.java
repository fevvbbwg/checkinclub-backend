package com.checkinclub.checkinclub_back.domain.adminconsole.service;

import com.checkinclub.checkinclub_back.domain.adminconsole.repository.AdminConsoleRecordRepository;
import com.checkinclub.checkinclub_back.domain.personal.checkin.repository.CheckInRepository;
import com.checkinclub.checkinclub_back.domain.personal.goal.enums.GoalStatus;
import com.checkinclub.checkinclub_back.domain.personal.goal.repository.GoalRepository;
import com.checkinclub.checkinclub_back.dto.response.AdminStatsOperationsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminStatsOperationsService {

    private static final ZoneId SERVICE_ZONE = ZoneId.of("Asia/Seoul");
    private static final Pattern REPORT_TITLE = Pattern.compile("^(USER|CHECKIN|CREW|GOAL) #(\\d+) 신고$");

    private final CheckInRepository checkins;
    private final GoalRepository goals;
    private final AdminConsoleRecordRepository records;

    public AdminStatsOperationsResponse getOperations(LocalDate from, LocalDate to) {
        LocalDateTime fromInclusive = from.atStartOfDay();
        LocalDateTime toExclusive = to.plusDays(1).atStartOfDay();
        Map<LocalDate, MutableTrend> daily = new LinkedHashMap<>();
        from.datesUntil(to.plusDays(1)).forEach(date -> daily.put(date, new MutableTrend()));

        long totalCheckins = checkins.countCheckinsBetween(from, to);
        long activeMembers = checkins.countDistinctUsersByCheckinDateBetween(from, to);
        for (Object[] row : checkins.countCheckinsAndUsersByDateBetween(from, to)) {
            MutableTrend trend = daily.get((LocalDate) row[0]);
            if (trend != null) {
                trend.checkins = number(row[1]);
                trend.activeMembers = number(row[2]);
            }
        }

        long goalsStarted = 0;
        long cohortGoalsCompleted = 0;
        long pausedGoalsInCohort = 0;
        for (Object[] row : goals.countGoalCohortByStartDateBetween(from, to)) {
            LocalDate date = (LocalDate) row[0];
            long started = number(row[1]);
            long completed = number(row[2]);
            long paused = number(row[3]);
            MutableTrend trend = daily.get(date);
            if (trend != null) {
                trend.goalsStarted = started;
                trend.pausedGoals = paused;
            }
            goalsStarted += started;
            cohortGoalsCompleted += completed;
            pausedGoalsInCohort += paused;
        }

        for (GoalRepository.GoalCompletedAtRow row : goals.findCompletionsBetween(fromInclusive, toExclusive)) {
            LocalDate date = row.getCompletedAt().toLocalDate();
            MutableTrend trend = daily.get(date);
            if (trend != null) trend.goalsCompleted++;
        }

        List<AdminConsoleRecordRepository.AdminStatsRecordRow> reportRows =
                records.findStatsRows("REPORT", fromInclusive, toExclusive);
        Map<String, Long> reportCategories = new LinkedHashMap<>();
        Map<ReportTarget, Long> targetCounts = new HashMap<>();
        long openReports = 0;
        for (AdminConsoleRecordRepository.AdminStatsRecordRow row : reportRows) {
            LocalDate date = row.getCreatedAt().toLocalDate();
            MutableTrend trend = daily.get(date);
            if (trend != null) trend.reports++;
            if ("OPEN".equalsIgnoreCase(row.getStatus()) || "IN_PROGRESS".equalsIgnoreCase(row.getStatus())) {
                openReports++;
            }
            Matcher matcher = REPORT_TITLE.matcher(row.getTitle() == null ? "" : row.getTitle().trim());
            String type = matcher.matches() ? matcher.group(1) : "기타";
            reportCategories.merge(type, 1L, Long::sum);
            if (matcher.matches() && row.getRelatedId() != null) {
                targetCounts.merge(new ReportTarget(type, row.getRelatedId()), 1L, Long::sum);
            }
        }

        List<AdminConsoleRecordRepository.AdminStatsRecordRow> requestRows =
                records.findStatsRows("USER_DATA_REQUEST", fromInclusive, toExclusive);
        for (AdminConsoleRecordRepository.AdminStatsRecordRow row : requestRows) {
            MutableTrend trend = daily.get(row.getCreatedAt().toLocalDate());
            if (trend != null) trend.dataRequests++;
        }

        long repeatedReportTargets = targetCounts.values().stream().filter(count -> count > 1).count();
        long goalsCompleted = goals.countByStatusAndCompletedAtGreaterThanEqualAndCompletedAtLessThan(
                GoalStatus.COMPLETED, fromInclusive, toExclusive);
        long overdueActiveGoals = goals.countByStatusAndTargetDateBefore(
                GoalStatus.GOAL_ACTIVE, LocalDate.now(SERVICE_ZONE));
        double completionRate = goalsStarted == 0
                ? 0.0
                : Math.round(cohortGoalsCompleted * 1000.0 / goalsStarted) / 10.0;

        List<AdminStatsOperationsResponse.ReportCategory> categories = reportCategories.entrySet().stream()
                .map(entry -> new AdminStatsOperationsResponse.ReportCategory(entry.getKey(), entry.getValue()))
                .toList();
        List<AdminStatsOperationsResponse.DailyTrend> dailyTrend = new ArrayList<>(daily.size());
        daily.forEach((date, trend) -> dailyTrend.add(new AdminStatsOperationsResponse.DailyTrend(
                date, trend.checkins, trend.activeMembers, trend.goalsStarted,
                trend.goalsCompleted, trend.pausedGoals, trend.reports, trend.dataRequests)));

        var summary = new AdminStatsOperationsResponse.Summary(
                totalCheckins, activeMembers, goalsStarted, goalsCompleted, cohortGoalsCompleted,
                completionRate, pausedGoalsInCohort, overdueActiveGoals, reportRows.size(), openReports,
                repeatedReportTargets, 0, null, requestRows.size());

        // Membership history and report resolution timestamps are not stored reliably enough for these views.
        return new AdminStatsOperationsResponse(from, to, summary, dailyTrend, null, categories);
    }

    private long number(Object value) {
        return value instanceof Number count ? count.longValue() : 0L;
    }

    private record ReportTarget(String type, Long id) {}

    private static final class MutableTrend {
        private long checkins;
        private long activeMembers;
        private long goalsStarted;
        private long goalsCompleted;
        private long pausedGoals;
        private long reports;
        private long dataRequests;
    }
}
