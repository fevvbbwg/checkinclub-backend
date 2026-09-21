package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.personal.checkin.dto.response.CheckInFeedResponse;
import com.checkinclub.checkinclub_back.domain.personal.checkin.service.CheckInService;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/checkins")
@RequiredArgsConstructor
public class AdminCheckInController {

    private final CheckInService checkInService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CheckInFeedResponse>>> getAllCheckInFeed() {
        // 실제 DB에서 전체 체크인 피드 목록 조회 (userId: 0L, filter: "ALL")
        List<CheckInFeedResponse> response = checkInService.getCheckInFeed(0L, "ALL");
        return ResponseEntity.ok(ApiResponse.success(response, "실제 체크인 피드 조회 성공"));
    }
}