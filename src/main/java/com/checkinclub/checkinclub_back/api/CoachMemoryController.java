package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.ai.memory.dto.MemoryResponse;
import com.checkinclub.checkinclub_back.domain.ai.memory.service.MemoryRefreshService;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import com.checkinclub.checkinclub_back.global.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/coach/memories")
@RequiredArgsConstructor
public class CoachMemoryController {

    private final MemoryRefreshService memoryRefreshService;

    // 체키가 아는 나 — 지금 알고 있는 사실 목록
    @GetMapping
    public ResponseEntity<ApiResponse<List<MemoryResponse>>> getMyMemories() {
        Long userId = SecurityUtil.getCurrentUserId();
        List<MemoryResponse> memories = memoryRefreshService.findVisible(userId).stream()
                .map(MemoryResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.success(memories, "체키가 알고 있는 사실이에요."));
    }

    // 체크인 기록으로 사실을 다시 계산
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<List<MemoryResponse>>> refreshMyMemories() {
        Long userId = SecurityUtil.getCurrentUserId();
        memoryRefreshService.refreshRuleFacts(userId);
        List<MemoryResponse> memories = memoryRefreshService.findVisible(userId).stream()
                .map(MemoryResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.success(memories, "체크인 기록으로 다시 계산했어요."));
    }
}
