package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.adminconsole.repository.AdminConsoleRecordRepository;
import com.checkinclub.checkinclub_back.domain.adminconsole.service.AdminOperationsStatsService;
import com.checkinclub.checkinclub_back.domain.social.crew.enums.CrewStatus;
import com.checkinclub.checkinclub_back.domain.social.crew.repository.CrewRepository;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
public class AdminStatsController {
    private static final ZoneId SERVICE_ZONE = ZoneId.of("Asia/Seoul");
    private static final long MAX_RANGE_DAYS = 90;
    private static final String OPERATIONAL_USER = "u.is_test_account = false and u.role not in ('ROLE_ADMIN','ROLE_ADMIN_READ_ONLY')";

    private final CrewRepository crews;
    private final AdminConsoleRecordRepository records;
    private final JdbcTemplate jdbc;
    private final AdminOperationsStatsService operationsStats;

    @GetMapping("/operations")
    public ResponseEntity<ApiResponse<Map<String, Object>>> operations(@RequestParam LocalDate from, @RequestParam LocalDate to) {
        validateRange(from, to);
        return ResponseEntity.ok(ApiResponse.success(operationsStats.operations(from, to), "기간별 운영 통계 조회 성공"));
    }

    @GetMapping("/checkins/daily")
    public ResponseEntity<ApiResponse<Map<String, Object>>> dailyCheckins(@RequestParam LocalDate from, @RequestParam LocalDate to) {
        validateRange(from, to);
        Map<String, Object> operations = operationsStats.operations(from, to);
        Map<?, ?> summary = (Map<?, ?>) operations.get("summary");
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("from", from.toString());
        data.put("to", to.toString());
        data.put("totalCheckins", summary.get("checkins"));
        data.put("dailyTrend", operations.get("dailyTrend"));
        return ResponseEntity.ok(ApiResponse.success(data, "일별 체크인 통계 조회 성공"));
    }

    private void validateRange(LocalDate from, LocalDate to) {
        if (from == null || to == null || to.isBefore(from)
                || ChronoUnit.DAYS.between(from, to) >= MAX_RANGE_DAYS
                || to.isAfter(LocalDate.now(SERVICE_ZONE))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "날짜 범위는 오늘까지의 연속된 최대 90일이어야 합니다.");
        }
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<Map<String, Object>>> summary() {
        long activeCrews = crews.countByStatus(CrewStatus.RECRUITING)
                + crews.countByStatus(CrewStatus.WAITING_TO_START)
                + crews.countByStatus(CrewStatus.IN_PROGRESS);
        long totalReports = records.countByRecordTypeAndStatusNot("REPORT", "ARCHIVED");
        long openReports = records.countByRecordTypeAndStatusIn("REPORT", List.of("OPEN", "IN_PROGRESS"));

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalUsers", count("select count(*) from users u where " + OPERATIONAL_USER));
        data.put("totalCheckins", count("select count(*) from checkins c join users u on u.user_id = c.user_id where " + OPERATIONAL_USER));
        data.put("todayCheckins", count("select count(*) from checkins c join users u on u.user_id = c.user_id where c.checkin_date = ? and " + OPERATIONAL_USER, LocalDate.now()));
        data.put("activeCrews", activeCrews);
        data.put("totalGoals", count("select count(*) from goals g join users u on u.user_id = g.user_id where g.status <> 'DELETED' and " + OPERATIONAL_USER));
        data.put("activeGoals", count("select count(*) from goals g join users u on u.user_id = g.user_id where g.status in ('GOAL_ACTIVE','ACTIVE') and " + OPERATIONAL_USER));
        data.put("totalReports", totalReports);
        data.put("openReports", openReports);
        data.put("totalNotices", records.countByRecordType("NOTICE"));
        data.put("totalPushRequests", records.countByRecordType("PUSH"));
        return ResponseEntity.ok(ApiResponse.success(data, "통계 요약 조회 성공"));
    }

    private long count(String sql, Object... args) {
        Long value = jdbc.queryForObject(sql, Long.class, args);
        return value == null ? 0 : value;
    }
}
