package com.checkinclub.checkinclub_back.domain.adminconsole.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

/** Aggregates persisted data in SQL; no page-size-dependent client totals. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true, isolation = org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
public class AdminOperationsStatsService {
    private final JdbcTemplate jdbc;
    private static final String OPEN = "status NOT IN ('COMPLETED','RESOLVED','REJECTED','ARCHIVED')";

    public Map<String, Object> operations(LocalDate from, LocalDate to) {
        if (from == null || to == null || to.isBefore(from) || ChronoUnit.DAYS.between(from, to) > 365)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "날짜 범위는 1일부터 최대 366일까지입니다.");
        LocalDateTime start = from.atStartOfDay(), end = to.plusDays(1).atStartOfDay();
        Map<LocalDate, Map<String, Object>> days = new LinkedHashMap<>();
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("date", d.toString());
            for (String key : List.of("checkins", "activeMembers", "goalsStarted", "goalsCompleted", "pausedGoals", "reports", "dataRequests")) row.put(key, 0L);
            days.put(d, row);
        }
        jdbc.query("SELECT c.checkin_date, COUNT(*), COUNT(DISTINCT c.user_id) FROM checkins c JOIN users u ON u.user_id = c.user_id WHERE u.is_test_account = false AND u.role NOT IN ('ROLE_ADMIN','ROLE_ADMIN_READ_ONLY') AND c.checkin_date BETWEEN ? AND ? GROUP BY c.checkin_date",
                rs -> { var row = days.get(rs.getDate(1).toLocalDate()); row.put("checkins", rs.getLong(2)); row.put("activeMembers", rs.getLong(3)); }, from, to);
        daily(days, "goalsStarted", "SELECT g.start_date, COUNT(*) FROM goals g JOIN users u ON u.user_id = g.user_id WHERE u.is_test_account = false AND u.role NOT IN ('ROLE_ADMIN','ROLE_ADMIN_READ_ONLY') AND g.status <> 'DELETED' AND g.start_date BETWEEN ? AND ? GROUP BY g.start_date", from, to);
        daily(days, "goalsCompleted", "SELECT CAST(g.completed_at AS DATE), COUNT(*) FROM goals g JOIN users u ON u.user_id = g.user_id WHERE u.is_test_account = false AND u.role NOT IN ('ROLE_ADMIN','ROLE_ADMIN_READ_ONLY') AND g.status = 'COMPLETED' AND g.completed_at >= ? AND g.completed_at < ? GROUP BY CAST(g.completed_at AS DATE)", start, end);
        daily(days, "pausedGoals", "SELECT g.start_date, COUNT(*) FROM goals g JOIN users u ON u.user_id = g.user_id WHERE u.is_test_account = false AND u.role NOT IN ('ROLE_ADMIN','ROLE_ADMIN_READ_ONLY') AND g.status = 'PAUSED' AND g.start_date BETWEEN ? AND ? GROUP BY g.start_date", from, to);
        daily(days, "reports", "SELECT CAST(created_at AS DATE), COUNT(*) FROM admin_console_records WHERE record_type = 'REPORT' AND status <> 'ARCHIVED' AND created_at >= ? AND created_at < ? GROUP BY CAST(created_at AS DATE)", start, end);
        daily(days, "dataRequests", "SELECT CAST(created_at AS DATE), COUNT(*) FROM admin_console_records WHERE record_type = 'USER_DATA_REQUEST' AND status <> 'ARCHIVED' AND created_at >= ? AND created_at < ? GROUP BY CAST(created_at AS DATE)", start, end);
        Map<String, Object> summary = new LinkedHashMap<>();
        for (String key : List.of("checkins", "goalsStarted", "goalsCompleted", "pausedGoals", "reports", "dataRequests"))
            summary.put(key, days.values().stream().mapToLong(r -> ((Number) r.get(key)).longValue()).sum());
        summary.put("activeMembers", count("SELECT COUNT(DISTINCT c.user_id) FROM checkins c JOIN users u ON u.user_id = c.user_id WHERE u.is_test_account = false AND u.role NOT IN ('ROLE_ADMIN','ROLE_ADMIN_READ_ONLY') AND c.checkin_date BETWEEN ? AND ?", from, to));
        long cohort = ((Number) summary.get("goalsStarted")).longValue();
        long completed = count("SELECT COUNT(*) FROM goals g JOIN users u ON u.user_id = g.user_id WHERE u.is_test_account = false AND u.role NOT IN ('ROLE_ADMIN','ROLE_ADMIN_READ_ONLY') AND g.start_date BETWEEN ? AND ? AND g.status = 'COMPLETED' AND g.completed_at < ?", from, to, end);
        summary.put("cohortGoalsCompleted", completed);
        summary.put("cohortCompletionRate", percent(completed, cohort));
        summary.put("pausedGoalsInCohort", summary.remove("pausedGoals"));
        summary.put("overdueActiveGoals", count("SELECT COUNT(*) FROM goals g JOIN users u ON u.user_id = g.user_id WHERE u.is_test_account = false AND u.role NOT IN ('ROLE_ADMIN','ROLE_ADMIN_READ_ONLY') AND g.status IN ('GOAL_ACTIVE','ACTIVE') AND g.target_date < ?", to));
        summary.put("openReports", count("SELECT COUNT(*) FROM admin_console_records WHERE record_type = 'REPORT' AND " + OPEN + " AND created_at >= ? AND created_at < ?", start, end));
        summary.put("repeatedReportTargets", count("SELECT COUNT(*) FROM (SELECT title FROM admin_console_records WHERE record_type = 'REPORT' AND status <> 'ARCHIVED' AND related_id IS NOT NULL AND created_at >= ? AND created_at < ? GROUP BY title, related_id HAVING COUNT(*) > 1) repeated", start, end));
        var resolution = jdbc.query("SELECT created_at, resolution_at FROM admin_console_records WHERE record_type = 'REPORT' AND status IN ('RESOLVED','COMPLETED','REJECTED') AND resolution_at IS NOT NULL AND created_at >= ? AND created_at < ?", (rs, n) -> Math.max(0, Duration.between(rs.getTimestamp(1).toLocalDateTime(), rs.getTimestamp(2).toLocalDateTime()).toSeconds() / 3600.0), start, end);
        summary.put("reportsWithResolutionTime", resolution.size());
        summary.put("averageReportResolutionHours", resolution.stream().mapToDouble(Double::doubleValue).average().orElse(0));
        var categories = jdbc.query("SELECT title, COUNT(*) FROM admin_console_records WHERE record_type = 'REPORT' AND status <> 'ARCHIVED' AND created_at >= ? AND created_at < ? GROUP BY title", (rs, n) -> Map.entry(targetType(rs.getString(1)), rs.getLong(2)), start, end);
        Map<String, Long> grouped = new TreeMap<>();
        categories.forEach(row -> grouped.merge(row.getKey(), row.getValue(), Long::sum));
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("from", from); result.put("to", to); result.put("timezone", "Asia/Seoul");
        result.put("generatedAt", OffsetDateTime.now(ZoneId.of("Asia/Seoul")));
        result.put("summary", summary); result.put("dailyTrend", new ArrayList<>(days.values()));
        result.put("reportCategories", grouped.entrySet().stream().map(e -> Map.of("type", e.getKey(), "count", e.getValue())).toList());
        result.put("lowParticipationCrews", crewParticipation(from, to));
        return result;
    }

    private List<Map<String, Object>> crewParticipation(LocalDate from, LocalDate to) {
        long length = ChronoUnit.DAYS.between(from, to) + 1;
        LocalDate previousFrom = from.minusDays(length), previousTo = from.minusDays(1);
        return jdbc.query("""
                SELECT w.workspace_id, w.name, COUNT(DISTINCT u.user_id),
                  COUNT(DISTINCT CASE WHEN c.checkin_date BETWEEN ? AND ? THEN u.user_id END),
                  COUNT(DISTINCT CASE WHEN c.checkin_date BETWEEN ? AND ? THEN u.user_id END)
                FROM workspaces w LEFT JOIN workspace_members m ON m.workspace_id = w.workspace_id
                LEFT JOIN users u ON u.user_id = m.user_id AND u.is_test_account = false AND u.role NOT IN ('ROLE_ADMIN','ROLE_ADMIN_READ_ONLY')
                LEFT JOIN goals g ON g.workspace_id = w.workspace_id AND g.user_id = m.user_id
                LEFT JOIN actions a ON a.goal_id = g.goal_id
                LEFT JOIN checkins c ON c.action_id = a.action_id AND c.user_id = m.user_id AND c.checkin_date BETWEEN ? AND ?
                WHERE w.status IN ('RECRUITING','WAITING_TO_START','IN_PROGRESS')
                GROUP BY w.workspace_id, w.name
                ORDER BY CASE WHEN COUNT(DISTINCT u.user_id) = 0 THEN 0 ELSE
                  1.0 * COUNT(DISTINCT CASE WHEN c.checkin_date BETWEEN ? AND ? THEN u.user_id END) / COUNT(DISTINCT u.user_id) END,
                  w.workspace_id
                """, (rs, n) -> {
            long members = rs.getLong(3), active = rs.getLong(4), previous = rs.getLong(5);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("crewId", rs.getLong(1)); row.put("crewName", rs.getString(2)); row.put("currentMembers", members);
            row.put("activeMembers", active); row.put("participationRate", percent(active, members));
            row.put("previousActiveMembers", previous); row.put("participationChangePercentagePoints", Math.round((percent(active, members) - percent(previous, members)) * 10) / 10.0);
            return row;
        }, from, to, previousFrom, previousTo, previousFrom, to, from, to).stream()
                .filter(row -> ((Number) row.get("participationRate")).doubleValue() < 50
                        || ((Number) row.get("participationChangePercentagePoints")).doubleValue() <= -10)
                .limit(20).toList();
    }

    private void daily(Map<LocalDate, Map<String, Object>> days, String key, String sql, Object... args) {
        jdbc.query(sql, rs -> { var day = days.get(rs.getDate(1).toLocalDate()); if (day != null) day.put(key, rs.getLong(2)); }, args);
    }
    private long count(String sql, Object... args) { Long value = jdbc.queryForObject(sql, Long.class, args); return value == null ? 0 : value; }
    private static double percent(long value, long total) { return total == 0 ? 0 : Math.round(value * 1000.0 / total) / 10.0; }
    private static String targetType(String title) { if (title == null) return "OTHER"; String type = title.split("\\s+", 2)[0]; return Set.of("USER", "CHECKIN", "CREW", "GOAL").contains(type) ? type : "OTHER"; }
}
