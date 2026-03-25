package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.action.dto.request.ActionCreateRequest;
import com.checkinclub.checkinclub_back.domain.action.dto.response.ActionResponse;
import com.checkinclub.checkinclub_back.domain.action.service.ActionService;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/actions")
@RequiredArgsConstructor
public class ActionController {

    private final ActionService actionService;

    @PostMapping
    public ApiResponse<ActionResponse> createAction(@Valid @RequestBody ActionCreateRequest request) {
        ActionResponse response = actionService.createAction(request);
        return ApiResponse.success(response);
    }

    @GetMapping("/goal/{goalId}")
    public ApiResponse<List<ActionResponse>> getGoalActions(@PathVariable Long goalId) {
        List<ActionResponse> response = actionService.getGoalActions(goalId);
        return ApiResponse.success(response);
    }
}
