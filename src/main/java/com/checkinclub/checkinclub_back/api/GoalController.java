package com.checkinclub.checkinclub_back.api;


import com.checkinclub.checkinclub_back.domain.goal.dto.request.GoalCreateRequest;
import com.checkinclub.checkinclub_back.domain.goal.dto.response.GoalResponse;
import com.checkinclub.checkinclub_back.domain.goal.service.GoalService;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/goals")
@RequiredArgsConstructor
public class GoalController {

    private final GoalService goalService;

    @PostMapping
    public ApiResponse<GoalResponse> createGoal(@Valid @RequestBody GoalCreateRequest request) {
        GoalResponse response = goalService.createGoal(request);
        return ApiResponse.raceSuccess(response, "새로운 레이스 코스가 준비되었습니다!");
    }


    @PatchMapping("/{goalId}/start")
    public ApiResponse<GoalResponse> startGoal(@PathVariable Long goalId) {
        GoalResponse response = goalService.startGoal(goalId);
        return ApiResponse.raceSuccess(response, "레이스를 다시 시작합니다!");
    }


    @PatchMapping("/{goalId}/pause")
    public ApiResponse<Void> pauseGoal(@PathVariable Long goalId) {
        goalService.pauseGoal(goalId);
        return ApiResponse.success("레이스가 일시 정지되었습니다.");
    }


    @PatchMapping("/{goalId}/complete")
    public ApiResponse<GoalResponse> completeGoal(@PathVariable Long goalId) {
        GoalResponse response = goalService.completeGoal(goalId);
        return ApiResponse.raceSuccess(response, "완주! 결승선 통과! 축하합니다! ");
    }
}
