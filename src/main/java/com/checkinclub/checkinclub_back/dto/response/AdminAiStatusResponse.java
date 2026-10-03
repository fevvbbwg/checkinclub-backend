package com.checkinclub.checkinclub_back.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class AdminAiStatusResponse {
    private double acceptanceRate;   // 재설계 수락률 (ex: 68.2)
    private int acceptedCount;      // 수락 건수
    private int rejectedCount;      // 거절 건수
    private double llmSuccessRate;   // LLM 성공률 (ex: 99.1)
    private double groqSuccessRate;  // Groq 성공률 (ex: 99.6)
    private double ollamaSuccessRate;// Ollama 성공률 (ex: 98.2)
    private int avgResponseTimeMs;  // 평균 응답 시간 (ex: 320ms)
    private List<ModelUsage> modelUsages; // 모델별 사용량
    private boolean telemetryAvailable; // 모델 호출 telemetry 수집 여부

    @Getter
    @Builder
    public static class ModelUsage {
        private String modelName;
        private int requestCount;
        private double errorRate;
    }
}