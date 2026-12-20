package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.adminconsole.repository.AdminConsoleRecordRepository;
import com.checkinclub.checkinclub_back.domain.adminconsole.service.AdminStatsOperationsService;
import com.checkinclub.checkinclub_back.domain.personal.checkin.repository.CheckInRepository;
import com.checkinclub.checkinclub_back.domain.personal.goal.repository.GoalRepository;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import com.checkinclub.checkinclub_back.domain.social.crew.enums.CrewStatus;
import com.checkinclub.checkinclub_back.domain.social.crew.repository.CrewRepository;
import com.checkinclub.checkinclub_back.dto.response.AdminStatsOperationsResponse;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
public class AdminStatsController {
    private final UserRepository users;
    private final CheckInRepository checkins;
    private final CrewRepository crews;
    private final GoalRepository goals;
    private final AdminConsoleRecordRepository records;
    private final AdminStatsOperationsService operations;

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<Map<String, Object>>> summary() {
        var allGoals = goals.findAll();
        long activeCrews = crews.countByStatus(CrewStatus.RECRUITING) + crews.countByStatus(CrewStatus.WAITING_TO_START) + crews.countByStatus(CrewStatus.IN_PROGRESS);
        long activeGoals = allGoals.stream().filter(goal -> goal.getStatus() != null && goal.getStatus().name().contains("ACTIVE")).count();
        long reports = records.countByRecordTypeAndStatusNot("REPORT", "ARCHIVED");
        long openReports = records.countByRecordTypeAndStatusIn("REPORT", java.util.List.of("OPEN", "IN_PROGRESS"));
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalUsers", users.count());
        data.put("totalCheckins", checkins.count());
        data.put("todayCheckins", checkins.countByCheckinDate(LocalDate.now()));
        data.put("activeCrews", activeCrews);
        data.put("totalGoals", allGoals.size());
        data.put("activeGoals", activeGoals);
        data.put("totalReports", reports);
        data.put("openReports", openReports);
        data.put("totalNotices", records.countByRecordType("NOTICE"));
        data.put("totalPushRequests", records.countByRecordType("PUSH"));
        return ResponseEntity.ok(ApiResponse.success(data, "통계 요약 조회 성공"));
    }

    @GetMapping("/operations")
    public ResponseEntity<ApiResponse<AdminStatsOperationsResponse>> operations(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
        if (from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "조회 시작일은 종료일보다 늦을 수 없습니다.");
        }
        if (to.isAfter(today)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "조회 종료일은 오늘 이후일 수 없습니다.");
        }
        if (ChronoUnit.DAYS.between(from, to) > 89) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "한 번에 최대 90일의 통계만 조회할 수 있습니다.");
        }
        return ResponseEntity.ok(ApiResponse.success(operations.getOperations(from, to), "기간별 운영 통계 조회 성공"));
    }
}
