package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.adminconsole.repository.AdminConsoleRecordRepository;
import com.checkinclub.checkinclub_back.domain.personal.checkin.repository.CheckInRepository;
import com.checkinclub.checkinclub_back.domain.personal.goal.repository.GoalRepository;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import com.checkinclub.checkinclub_back.domain.social.crew.enums.CrewStatus;
import com.checkinclub.checkinclub_back.domain.social.crew.repository.CrewRepository;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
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
}
