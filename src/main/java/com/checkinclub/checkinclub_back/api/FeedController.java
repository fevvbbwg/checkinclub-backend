package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.social.feed.dto.request.FeedCreateRequest;
import com.checkinclub.checkinclub_back.domain.social.feed.dto.response.CheckInFeedResponse;
import com.checkinclub.checkinclub_back.domain.social.feed.service.CheckInFeedQueryService;
import com.checkinclub.checkinclub_back.domain.social.feed.service.FeedService;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import com.checkinclub.checkinclub_back.global.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/feeds")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FeedController {

    private final CheckInFeedQueryService checkInFeedQueryService;
    private final FeedService feedService;

    /**
     * 1. 체크인 인증 피드 조회 (기존 기능)
     */
    @GetMapping("/checkins")
    public ResponseEntity<ApiResponse<List<CheckInFeedResponse>>> getMyCheckInFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Long userId = SecurityUtil.getCurrentUserId();
        List<CheckInFeedResponse> response = checkInFeedQueryService.getMyCheckInFeed(userId, page, size);
        return ResponseEntity.ok(ApiResponse.success(response, "체크인 인증 피드를 조회했습니다."));
    }

    /**
     * 2. 개인 피드 작성 (POST) [SCRUM-112]
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Long>> createFeed(@RequestBody FeedCreateRequest request) {
        Long userId = SecurityUtil.getCurrentUserId();
        Long feedId = feedService.createFeed(request, userId);
        return ResponseEntity.ok(ApiResponse.success(feedId, "피드가 성공적으로 등록되었습니다."));
    }

    /**
     * 3. 개인 피드 수정 (PATCH) [SCRUM-112]
     */
    @PatchMapping("/{feedId}")
    public ResponseEntity<ApiResponse<Void>> updateFeed(
            @PathVariable Long feedId,
            @RequestBody String content
    ) {
        Long userId = SecurityUtil.getCurrentUserId();
        feedService.updateFeed(feedId, content, userId);
        return ResponseEntity.ok(ApiResponse.success(null, "피드가 수정되었습니다."));
    }

    /**
     * 4. 개인 피드 삭제 (DELETE) [SCRUM-112]
     */
    @DeleteMapping("/{feedId}")
    public ResponseEntity<ApiResponse<Void>> deleteFeed(@PathVariable Long feedId) {
        Long userId = SecurityUtil.getCurrentUserId();
        feedService.deleteFeed(feedId, userId);
        return ResponseEntity.ok(ApiResponse.success(null, "피드가 삭제되었습니다."));
    }
}