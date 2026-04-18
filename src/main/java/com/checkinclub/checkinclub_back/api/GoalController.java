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
@RequestMapping("/api/goals") // 🚀 프론트 연동을 위해 /api/goals로 경로를 표준화했습니다.
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class GoalController {

    private final GoalService goalService;

    /**
     * 1. 새로운 목표 생성 (POST /api/goals)
     * AI 분석을 통해 레이스 코스를 자동으로 설계합니다.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<GoalResponse>> createGoal(@RequestBody GoalCreateRequest request) {
        Long userId = SecurityUtil.getCurrentUserId();
        GoalResponse response = goalService.createGoal(userId, request);
        return ResponseEntity.ok(ApiResponse.raceSuccess(response, "새로운 레이스 코스가 설계되었습니다!!"));
    }

    /**
     * 2. 오늘의 레이스 목록 조회 (GET /api/goals/today) 🏁 [추가]
     * 홈 화면에서 오늘 수행해야 할 목표 리스트를 보여줄 때 사용합니다.
     */
    @GetMapping("/today")
    public ResponseEntity<ApiResponse<List<GoalResponse>>> getTodayGoals() {
        Long userId = SecurityUtil.getCurrentUserId();
        List<GoalResponse> response = goalService.getTodayGoals(userId);
        return ResponseEntity.ok(ApiResponse.success(response, "오늘 주행할 레이스 목록입니다."));
    }

    /**
     * 3. 진행 중인 전체 목표 목록 조회 (GET /api/goals/mygoals)
     */
    @GetMapping("/mygoals")
    public ResponseEntity<ApiResponse<List<GoalResponse>>> getMyGoals() {
        Long userId = SecurityUtil.getCurrentUserId();
        List<GoalResponse> response = goalService.getMyGoals(userId);
        return ResponseEntity.ok(ApiResponse.success(response, "진행 중인 레이스 목록입니다."));
    }

    /**
     * 4. 특정 목표의 특정 날짜 Task 목록 조회 (GET /api/goals/{goalId}/days/{date})
     */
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

        return ResponseEntity.ok(ApiResponse.success(response, "선택 날짜의 목표 task 목록입니다."));
    }

    /**
     * 5. 특정 목표 상세 조회 (GET /api/goals/{goalId})
     */
    @GetMapping("/{goalId}")
    public ResponseEntity<ApiResponse<GoalResponse>> getGoal(@PathVariable("goalId") Long goalId) {
        GoalResponse response = goalService.getGoalById(goalId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * 6. 특정 사용자의 목표 목록 조회 (GET /api/goals/users/{userId})
     */
    @GetMapping("/users/{userId}")
    public ResponseEntity<List<GoalResponse>> getUserGoals(@PathVariable Long userId) {
        return ResponseEntity.ok(goalService.getUserGoals(userId));
    }

    /**
     * 7. 목표 정보 수정 (PATCH /api/goals/{goalId})
     */
    @PatchMapping("/{goalId}")
    public ResponseEntity<GoalResponse> updateGoal(@PathVariable Long goalId, @RequestBody GoalCreateRequest request) {
        return ResponseEntity.ok(goalService.updateGoal(goalId, request));
    }

    /**
     * 8. 목표 삭제 (DELETE /api/goals/{goalId})
     */
    @DeleteMapping("/{goalId}")
    public ResponseEntity<Void> deleteGoal(@PathVariable Long goalId) {
        goalService.deleteGoal(goalId);
        return ResponseEntity.noContent().build();
    }

    /**
     * 9. 레이스 시작 (PATCH /api/goals/{goalId}/start)
     */
    @PatchMapping("/{goalId}/start")
    public ResponseEntity<GoalResponse> startGoal(@PathVariable Long goalId) {
        return ResponseEntity.ok(goalService.startGoal(goalId));
    }

    /**
     * 10. 레이스 일시정지 (PATCH /api/goals/{goalId}/pause)
     */
    @PatchMapping("/{goalId}/pause")
    public ResponseEntity<Void> pauseGoal(@PathVariable Long goalId) {
        goalService.pauseGoal(goalId);
        return ResponseEntity.ok().build();
    }

    /**
     * 11. 레이스 완주 (PATCH /api/goals/{goalId}/complete)
     */
    @PatchMapping("/{goalId}/complete")
    public ResponseEntity<GoalResponse> completeGoal(@PathVariable Long goalId) {
        return ResponseEntity.ok(goalService.completeGoal(goalId));
    }

    /**
     * 12. 목표별 체크인 상세 통계 조회 (GET /api/goals/{goalId}/checkins)
     */
    @GetMapping("/{goalId}/checkins")
    public ResponseEntity<ApiResponse<GoalCheckinsResponse>> getGoalCheckins(@PathVariable Long goalId) {
        Long userId = SecurityUtil.getCurrentUserId();
        GoalCheckinsResponse response = goalService.getGoalCheckins(goalId, userId);
        return ResponseEntity.ok(ApiResponse.success(response, "목표별 체크인 상세를 조회했습니다."));
    }

    /**
     * 13. 목표별 체크인 피드 조회 (GET /api/goals/{goalId}/feed)
     */
    @GetMapping("/{goalId}/feed")
    public ResponseEntity<ApiResponse<GoalFeedResponse>> getGoalFeed(
            @PathVariable Long goalId,
            @RequestParam(required = false, defaultValue = "ALL") String filter
    ) {
        Long userId = SecurityUtil.getCurrentUserId();
        GoalFeedResponse response = goalService.getGoalFeed(goalId, userId, filter);
        return ResponseEntity.ok(ApiResponse.success(response, "목표별 체크인 피드를 조회했습니다."));
    }

    /**
     * 14. 목표 열지도(Heatmap) 데이터 조회 (GET /api/goals/{goalId}/heatmap)
     */
    @GetMapping("/{goalId}/heatmap")
    public ResponseEntity<ApiResponse<GoalHeatmapResponse>> getGoalHeatmap(@PathVariable Long goalId) {
        Long userId = SecurityUtil.getCurrentUserId();
        GoalHeatmapResponse response = goalService.getGoalHeatmap(goalId, userId);
        return ResponseEntity.ok(ApiResponse.success(response, "목표 잔디 데이터입니다."));
    }
}