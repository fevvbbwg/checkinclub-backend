package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.action.dto.request.ActionCreateRequest;
import com.checkinclub.checkinclub_back.domain.action.dto.response.ActionDetailResponse;
import com.checkinclub.checkinclub_back.domain.action.dto.response.ActionResponse;
import com.checkinclub.checkinclub_back.domain.action.service.ActionService;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import com.checkinclub.checkinclub_back.global.security.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/actions")
@RequiredArgsConstructor
public class ActionController {

    private final ActionService actionService;

    @PostMapping("/{goalId}/actions/generate")
    public ResponseEntity<ApiResponse<List<ActionResponse>>> generateActions(
            @PathVariable Long goalId) {
        List<ActionResponse> response = actionService.generateActions(goalId);
        return ResponseEntity.ok(
                ApiResponse.raceSuccess(response, "AI 감독관이 레이스 코스를 설계했습니다!")
        );
    }

    @GetMapping("/{goalId}/actions")
    public ResponseEntity<ApiResponse<List<ActionResponse>>> getActions(
            @PathVariable Long goalId) {
        List<ActionResponse> response = actionService.getActionsByGoal(goalId);
        return ResponseEntity.ok(
                ApiResponse.success(response, "오늘의 레이스 코스입니다.")
        );
    }
    @GetMapping("/{actionId}/detail")
    public ResponseEntity<ApiResponse<ActionDetailResponse>> getActionDetail(
            @PathVariable Long actionId) {
        Long userId = SecurityUtil.getCurrentUserId();
        return ResponseEntity.ok(
                ApiResponse.success(actionService.getActionDetail(actionId, userId))
        );
    }
}
