package com.checkinclub.checkinclub_back.infra.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class AiService {
    @Value("${groq.api.key}")
    private String apiKey;
    @Value("${groq.api.url}")
    private String apiUrl;
    @Value("${groq.api.model}")
    private String model;

    private final WebClient webClient = WebClient.create();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String callAi(String prompt) {
        try {
            Map<String, Object> requestBody = Map.of(
                    "model", model,
                    "messages", List.of(
                            Map.of("role", "user", "content", prompt)
                    ),
                    "temperature", 0.7,
                    "max_tokens", 2048
            );

            String response = webClient.post()
                    .uri(apiUrl)
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(response);
            String text = root.path("choices")
                    .path(0)
                    .path("message")
                    .path("content")
                    .asText();

            log.debug("AI 응답: {}", text);
            return text;

        } catch (Exception e) {
            log.error("Groq API 호출 실패: {}", e.getMessage());
            throw new RuntimeException("AI 분석 실패: " + e.getMessage());
        }
    }

    public String analyzeGoalType(String userGoal, String userContext) {
        String prompt = String.format("""
                    해당 사용자의 목표를 분석해서 JSON으로만 응답하세요. 마크다운 없이 순수 JSON만.
                
                    사용자 목표: "%s"
                    사용자 상황: %s
                
                    응답 형식 (이 JSON 구조 그대로 응답)
                    {
                       "goalType": "TYPE_A 또는 TYPE_B 또는 TYPE_D",
                       "raceCourse": "레이싱 컨셉 코스명 한국어로 (예: 여름 바디 프로필 그랑프리)",
                       "typeSpecificData": {
                         "TYPE_A이면": {"start_value": 숫자, "target_value": 숫자, "current_value": start_value와동일, "unit": "단위", "direction": "DECREASE 또는 INCREASE"},
                         "TYPE_B이면": {"target_total": 숫자, "current_total": 0, "unit": "단위"},
                         "TYPE_D이면": {"target_days": 숫자, "success_days": 0, "current_streak": 0}
                       }
                
                   }
                    타입 판단 기준:
                - TYPE_A: 특정 수치에 도달 (체중 감량, 점수 달성, 저축 등)
                - TYPE_B: 총량 누적 (총 100km 달리기, 책 300페이지 등)
                - TYPE_D: 습관 반복 (매일/주 X회 무언가 하기)
                """, userGoal, userContext);

        return callAi(prompt);
    }

    public String generateActions(String goalTitle, String goalType, String typeDataJson, String userContext) {
        String prompt = String.format("""
                    목표에 맞는 구체적인 일일 행동(액션) 2~3개를 설계해주세요. 순수 JSON만 응답하세요.
                
                목표: "%s"
                목표 타입: %s
                목표 데이터: %s
                사용자 상황: %s
                
                응답 형식:
                {
                  "actions": [
                    {
                      "title": "액션명 (짧고 명확하게, 한국어)",
                      "description": "구체적인 설명 (한국어)",
                      "verificationGuide": "인증 방법 (사진, 수치 입력 등, 한국어)",
                      "recurrenceRule": "DAILY 또는 WEEKLY",
                      "difficultyLevel": 1에서5사이정수
                    }
                  ]
                }
                
                규칙:
                - 반드시 실행 가능한 수준으로
                - 레이싱 컨셉 유지 (완주, 코스, 피트스톱 등)
                - 모든 텍스트 한국어
                """, goalTitle, goalType, typeDataJson, userContext);

        return callAi(prompt);
    }

    public String analyzeUserPattern(String userContext) {
        String prompt = String.format("""
                레이싱 코치(AI 감독관) 입장에서 사용자의 목표 수행 성향을 분석해 진단을 JSON으로만 응답하세요. 마크다운 없이 순수 JSON만.

                사용자 정보/성향: %s

                응답 형식 (이 JSON 구조 그대로):
                {
                  "summary": "이 사용자를 한 문장으로 요약 (한국어, 따뜻한 레이싱 코치 말투)",
                  "insights": ["핵심 인사이트 2~3개 (집중되는 시간대, 페이스가 떨어지는 지점, 한 번에 잘 유지되는 행동 수 등 구체적으로, 각 한 문장, 한국어)"],
                  "suggestion": "다음 코스를 어떻게 설계하면 좋을지 한 줄 제안 (한국어)"
                }
                """, userContext);

        return callAi(prompt);
    }

    public String generateCheckinFeedback(String actionTitle, int streak) {
        String prompt = String.format("""
                레이서가 오늘 액션을 완주했습니다! 사용자의 컨텍스트를 반영한 레이싱 컨셉의 짧은 격려 메시지(5줄 정도)를  응답하세요.
                이모지 포함. 한국어. 다른 텍스트 없이 메시지만.
                
                완주한 액션: %s
                연속 완주: %d일
                """, actionTitle, streak);

        return callAi(prompt);
    }
}