
package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.personal.goal.dto.request.GoalCreateRequest;
import com.checkinclub.checkinclub_back.domain.personal.goal.dto.response.*;
import com.checkinclub.checkinclub_back.domain.personal.goal.service.GoalService;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import com.checkinclub.checkinclub_back.global.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/goals")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class GoalController {

    private final GoalService goalService;

    // 1. 목표 생성 (POST /goals)
    @PostMapping
    public ResponseEntity<ApiResponse<GoalResponse>> createGoal(@RequestBody GoalCreateRequest request) {
        Long userId = SecurityUtil.getCurrentUserId();
        GoalResponse response = goalService.createGoal(userId, request);
        return ResponseEntity.ok(ApiResponse.raceSuccess(response, "새로운 레이스 코스가 설계되었습니다!!"));
    }

    @GetMapping("/mygoals")
    public ResponseEntity<ApiResponse<List<GoalResponse>>> getMyGoals() {
        Long userId = SecurityUtil.getCurrentUserId();
        List<GoalResponse> response = goalService.getMyGoals(userId);
        return ResponseEntity.ok(
                ApiResponse.success(response, "진행 중인 레이스 목록입니다.")
        );
    }
    @GetMapping("/{goalId}/days/{date}")
    public ResponseEntity<ApiResponse<GoalDayTasksResponse>> getGoalDayTasks(
            @PathVariable Long goalId,
            @PathVariable String date
    ) {
        Long userId = SecurityUtil.getCurrentUserId();
        GoalDayTasksResponse response = goalService.getGoalDayTasks(
                goalId,
                userId,
                LocalDate.parse(date)
        );

        return ResponseEntity.ok(
                ApiResponse.success(response, "선택 날짜의 목표 task 목록입니다.")
        );
    }

    @GetMapping("/{goalId}")
    public ResponseEntity<ApiResponse<GoalResponse>> getGoal(@PathVariable("goalId") Long goalId) {
        GoalResponse response = goalService.getGoalById(goalId);
        return ResponseEntity.ok(
                ApiResponse.success(response)
        );
    }

    // 2. 특정 사용자의 목표 목록 조회 (GET /goals/users/{userId})
    @GetMapping("/users/{userId}")
    public ResponseEntity<List<GoalResponse>> getUserGoals(@PathVariable Long userId) {
        return ResponseEntity.ok(goalService.getUserGoals(userId));
    }

    //영서 너무 이쁘다 진자 어떡하지-이은제
    // [추가] 4. 목표 수정 (PATCH /goals/{goalId})
    @PatchMapping("/{goalId}")
    public ResponseEntity<GoalResponse> updateGoal(@PathVariable Long goalId, @RequestBody GoalCreateRequest request) {
        return ResponseEntity.ok(goalService.updateGoal(goalId, request));
    }

    // [추가] 5. 목표 삭제 (DELETE /goals/{goalId})
    @DeleteMapping("/{goalId}")
    public ResponseEntity<Void> deleteGoal(@PathVariable Long goalId) {
        goalService.deleteGoal(goalId);
        return ResponseEntity.noContent().build();
    }

    // --- 기존 레이싱 제어 ---

    @PatchMapping("/{goalId}/start")
    public ResponseEntity<GoalResponse> startGoal(@PathVariable Long goalId) {
        return ResponseEntity.ok(goalService.startGoal(goalId));
    }

    @PatchMapping("/{goalId}/pause")
    public ResponseEntity<Void> pauseGoal(@PathVariable Long goalId) {
        goalService.pauseGoal(goalId);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{goalId}/complete")
    public ResponseEntity<GoalResponse> completeGoal(@PathVariable Long goalId) {
        return ResponseEntity.ok(goalService.completeGoal(goalId));
    }
    @GetMapping("/{goalId}/checkins")
    public ResponseEntity<ApiResponse<GoalCheckinsResponse>> getGoalCheckins(
            @PathVariable Long goalId
    ) {
        Long userId = SecurityUtil.getCurrentUserId();
        GoalCheckinsResponse response = goalService.getGoalCheckins(goalId, userId);

        return ResponseEntity.ok(
                ApiResponse.success(response, "목표별 체크인 상세를 조회했습니다.")
        );
    }
    @GetMapping("/{goalId}/feed")
    public ResponseEntity<ApiResponse<GoalFeedResponse>> getGoalFeed(
            @PathVariable Long goalId,
            @RequestParam(required = false, defaultValue = "ALL") String filter
    ) {
        Long userId = SecurityUtil.getCurrentUserId();
        GoalFeedResponse response = goalService.getGoalFeed(goalId, userId, filter);

        return ResponseEntity.ok(
                ApiResponse.success(response, "목표별 체크인 피드를 조회했습니다.")
        );
    }
    @GetMapping("/{goalId}/heatmap")
    public ResponseEntity<ApiResponse<GoalHeatmapResponse>> getGoalHeatmap(
            @PathVariable Long goalId
    ) {
        Long userId = SecurityUtil.getCurrentUserId();
        GoalHeatmapResponse response = goalService.getGoalHeatmap(goalId, userId);

        return ResponseEntity.ok(
                ApiResponse.success(response, "목표 잔디 데이터입니다.")
        );
    }
}
