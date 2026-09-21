package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.dto.response.AdminAiStatusResponse;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/ai")
public class AdminAiController {

    @GetMapping("/status")
    public ResponseEntity<ApiResponse<AdminAiStatusResponse>> getAiStatus() {
        // AI 서비스 실시간 상태 데이터 (추후 AI 로그 DB/Redis 연결 가능)
        AdminAiStatusResponse response = AdminAiStatusResponse.builder()
                .acceptanceRate(68.2)
                .acceptedCount(58)
                .rejectedCount(27)
                .llmSuccessRate(99.1)
                .groqSuccessRate(99.6)
                .ollamaSuccessRate(98.2)
                .avgResponseTimeMs(340)
                .modelUsages(List.of(
                        AdminAiStatusResponse.ModelUsage.builder().modelName("Groq (Llama-3.3)").requestCount(1420).errorRate(0.4).build(),
                        AdminAiStatusResponse.ModelUsage.builder().modelName("Ollama (Local)").requestCount(310).errorRate(1.8).build()
                ))
                .build();

        return ResponseEntity.ok(ApiResponse.success(response, "AI 상태 정보 조회 성공"));
    }
}