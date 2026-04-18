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

    /**
     * 오늘의 체크인 리스트 조회
     * 요청 시 오늘 생성된 태스크가 없다면 자동 생성해줍니다.
     */
    @GetMapping("/tasks/today")
    public ResponseEntity<ApiResponse<List<DailyCheckinTaskResponse>>> getTodayTasks() {
        Long userId = SecurityUtil.getCurrentUserId();

        // 오늘 자 할 일이 생성되지 않았다면 서비스에서 생성
        dailyCheckinTaskService.createTodayTasksForUser(userId);

        List<DailyCheckinTaskResponse> response = dailyCheckinTaskService.getTodayTasks(userId);
        return ResponseEntity.ok(ApiResponse.success(response, "오늘의 체크인 리스트 조회 성공"));
    }

    /**
     * 실제 체크인(완주) 수행
     * @param taskId 대상 태스크 ID
     * @param request 메모, 사진 URL, 수치 데이터 등
     */
    @PostMapping("/tasks/{taskId}")
    public ResponseEntity<ApiResponse<CheckInResponse>> doCheckIn(
            @PathVariable Long taskId,
            @RequestBody(required = false) CheckInRequest request
    ) {
        Long userId = SecurityUtil.getCurrentUserId();

        // 요청 본문이 비어있을 경우 기본 객체 생성
        if (request == null) {
            request = CheckInRequest.builder().taskId(taskId).build();
        } else {
            request.setTaskId(taskId);
        }

        // 서비스에서 경험치(EXP), 주행거리 추가 로직 수행
        CheckInResponse response = checkInService.doCheckIn(taskId, userId, request);

        // 🏁 레이싱 컨셉의 전용 성공 응답 (AI 피드백 포함)
        return ResponseEntity.ok(
                ApiResponse.raceSuccess(response, "완주! " + response.getAiFeedback())
        );
    }

    /**
     * 나의 체크인 히스토리 조회
     */
    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<CheckInFeedResponse>>> getCheckInHistory() {
        Long userId = SecurityUtil.getCurrentUserId();
        List<CheckInFeedResponse> response = checkInService.getCheckInHistory(userId);

        return ResponseEntity.ok(
                ApiResponse.success(response, "체크인 히스토리를 조회했습니다.")
        );
    }

    /**
     * 전체 유저 혹은 필터링된 체크인 피드 조회
     */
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