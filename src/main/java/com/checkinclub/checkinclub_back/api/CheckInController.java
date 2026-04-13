package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.personal.checkin.dto.request.CheckInRequest;
import com.checkinclub.checkinclub_back.domain.personal.checkin.dto.response.CheckInFeedResponse;
import com.checkinclub.checkinclub_back.domain.personal.checkin.dto.response.CheckInResponse;
import com.checkinclub.checkinclub_back.domain.personal.checkin.dto.response.DailyCheckinTaskResponse;
import com.checkinclub.checkinclub_back.domain.personal.checkin.service.CheckInService;
import com.checkinclub.checkinclub_back.domain.personal.checkin.service.DailyCheckinTaskService;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import com.checkinclub.checkinclub_back.global.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/checkins")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CheckInController {

    private final CheckInService checkInService;
    private final DailyCheckinTaskService dailyCheckinTaskService;

    @GetMapping("/tasks/today")
    public ResponseEntity<ApiResponse<List<DailyCheckinTaskResponse>>> getTodayTasks() {
        Long userId = SecurityUtil.getCurrentUserId();
        dailyCheckinTaskService.createTodayTasksForUser(userId);
        List<DailyCheckinTaskResponse> response = dailyCheckinTaskService.getTodayTasks(userId);
        return ResponseEntity.ok(ApiResponse.success(response, "오늘의 체크인 리스트 조회 성공"));
    }

    @PostMapping("/tasks/{taskId}")
    public ResponseEntity<ApiResponse<CheckInResponse>> doCheckIn(
            @PathVariable Long taskId,
            @RequestBody(required = false) CheckInRequest request
    ) {
        Long userId = SecurityUtil.getCurrentUserId();

        if (request == null) {
            request = CheckInRequest.builder().taskId(taskId).build();
        } else {
            request.setTaskId(taskId);
        }

        CheckInResponse response = checkInService.doCheckIn(taskId, userId, request);

        return ResponseEntity.ok(
                ApiResponse.raceSuccess(response, "완주! " + response.getAiFeedback())
        );
    }
    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<CheckInFeedResponse>>> getCheckInHistory() {
        Long userId = SecurityUtil.getCurrentUserId();
        List<CheckInFeedResponse> response = checkInService.getCheckInHistory(userId);

        return ResponseEntity.ok(
                ApiResponse.success(response, "체크인 히스토리를 조회했습니다.")
        );
    }
    @GetMapping("/feed")
    public ResponseEntity<ApiResponse<List<CheckInFeedResponse>>> getCheckInFeed(
            @RequestParam(required = false, defaultValue = "ALL") String filter
    ) {
        Long userId = SecurityUtil.getCurrentUserId();
        List<CheckInFeedResponse> response = checkInService.getCheckInFeed(userId, filter);

        return ResponseEntity.ok(
                ApiResponse.success(response, "체크인 피드를 조회했습니다.")
        );
    }
}