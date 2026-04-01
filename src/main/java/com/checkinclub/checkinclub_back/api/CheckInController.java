package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.personal.checkin.dto.request.CheckInRequest;
import com.checkinclub.checkinclub_back.domain.personal.checkin.dto.response.CheckInResponse;
import com.checkinclub.checkinclub_back.domain.personal.checkin.service.CheckInService;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import com.checkinclub.checkinclub_back.global.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/checkin")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CheckInController {

    private final CheckInService checkInService;

    @PostMapping("/{actionId}/checkin")
    public ResponseEntity<ApiResponse<CheckInResponse>> doCheckIn(
            @PathVariable Long actionId,
            @RequestBody(required = false) CheckInRequest request) {
        Long userId = SecurityUtil.getCurrentUserId();
        CheckInResponse response = checkInService.doCheckIn(actionId, userId, request);
        return ResponseEntity.ok(
                ApiResponse.raceSuccess(response, "완주! " + response.getAiFeedback())
        );
    }
}
