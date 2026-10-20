package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.personal.aisupervisor.repository.AIRecommendationRepository;
import com.checkinclub.checkinclub_back.dto.response.AdminAiStatusResponse;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/ai")
@RequiredArgsConstructor
public class AdminAiController {

    private final AIRecommendationRepository recommendationRepository;

    @GetMapping("/status")
    public ResponseEntity<ApiResponse<AdminAiStatusResponse>> getAiStatus() {
        long accepted = recommendationRepository.countByStatus("APPROVED");
        long rejected = recommendationRepository.countByStatus("REJECTED");
        long decided = accepted + rejected;
        Double acceptanceRate = decided == 0 ? null : Math.round((double) accepted / decided * 1000.0) / 10.0;

        AdminAiStatusResponse response = AdminAiStatusResponse.builder()
                .acceptanceRate(acceptanceRate)
                .acceptedCount(Math.toIntExact(accepted))
                .rejectedCount(Math.toIntExact(rejected))
                .llmSuccessRate(null)
                .groqSuccessRate(null)
                .ollamaSuccessRate(null)
                .avgResponseTimeMs(null)
                .modelUsages(null)
                .telemetryAvailable(false)
                .build();

        return ResponseEntity.ok(ApiResponse.success(response, "AI 추천 처리 현황 조회 성공"));
    }
}
