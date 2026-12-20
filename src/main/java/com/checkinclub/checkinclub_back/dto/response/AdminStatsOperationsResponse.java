package com.checkinclub.checkinclub_back.dto.response;

import java.time.LocalDate;
import java.util.List;

public record AdminStatsOperationsResponse(
        LocalDate from,
        LocalDate to,
        Summary summary,
        List<DailyTrend> dailyTrend,
        List<LowParticipationCrew> lowParticipationCrews,
        List<ReportCategory> reportCategories
) {
    public record Summary(
            long checkins,
            long activeMembers,
            long goalsStarted,
            long goalsCompleted,
            long cohortGoalsCompleted,
            double cohortCompletionRate,
            long pausedGoalsInCohort,
            long overdueActiveGoals,
            long reports,
            long openReports,
            long repeatedReportTargets,
            long reportsWithResolutionTime,
            Double averageReportResolutionHours,
            long dataRequests
    ) {}

    public record DailyTrend(
            LocalDate date,
            long checkins,
            long activeMembers,
            long goalsStarted,
            long goalsCompleted,
            long pausedGoals,
            long reports,
            long dataRequests
    ) {}

    public record LowParticipationCrew(
            long crewId,
            String crewName,
            long currentMembers,
            long activeMembers,
            double participationRate,
            long previousActiveMembers,
            double participationChangePercentagePoints
    ) {}

    public record ReportCategory(String type, long count) {}
}
