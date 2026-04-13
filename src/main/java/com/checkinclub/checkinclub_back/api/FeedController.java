package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.social.feed.dto.response.CheckInFeedResponse;
import com.checkinclub.checkinclub_back.domain.social.feed.service.CheckInFeedQueryService;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import com.checkinclub.checkinclub_back.global.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/feeds")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FeedController {

    private final CheckInFeedQueryService checkInFeedQueryService;

    @GetMapping("/checkins")
    public ResponseEntity<ApiResponse<List<CheckInFeedResponse>>> getMyCheckInFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Long userId = SecurityUtil.getCurrentUserId();
        List<CheckInFeedResponse> response = checkInFeedQueryService.getMyCheckInFeed(userId, page, size);
        return ResponseEntity.ok(ApiResponse.success(response, "체크인 인증 피드를 조회했습니다."));
    }
}
