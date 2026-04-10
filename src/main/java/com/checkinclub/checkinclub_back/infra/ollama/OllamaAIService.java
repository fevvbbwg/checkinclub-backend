package com.checkinclub.checkinclub_back.infra.ollama;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class OllamaAIService {

    @Value("${ollama.api.url}")
    private String apiUrl;

    @Value("${ollama.model}")
    private String model;

    private final WebClient webClient = WebClient.create();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // 공통 AI 호출 메서드
    public String callAi(String prompt) {
        try {
            Map<String, Object> requestBody = Map.of(
                    "model", model,
                    "messages", List.of(
                            Map.of("role", "user", "content", prompt)
                    ),
                    "stream", false
            );

            String response = webClient.post()
                    .uri(apiUrl)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(response);

            String text = root.path("message")
                    .path("content")
                    .asText();

            text = text.replaceAll("```json", "")
                    .replaceAll("```", "")
                    .trim();

            log.debug("--------------Ollama 응답: {}--------------", text);
            return text;

        } catch (WebClientResponseException e) {
            log.error("--------------Ollama API 호출 실패 - status: {}, body: {}--------------", e.getStatusCode(), e.getResponseBodyAsString(), e);
            throw new RuntimeException("--------------AI 분석 실패: " + e.getStatusCode() + " from POST " + apiUrl + "--------------");
        } catch (Exception e) {
            log.error("Ollama API 호출 실패", e);
            throw new RuntimeException("--------------AI 분석 실패: " + e.getMessage() + "--------------");
        }
    }

    //목표 타입 분석
    public String analyzeGoalType(String userGoal, String userContext) {
        String prompt = String.format("""
                해당 사용자의 목표를 분석해서 JSON으로만 응답하세요. 마크다운 없이 순수 JSON만.

                사용자 목표: "%s"
                사용자 상황: %s

                응답 형식 (이 JSON 구조 그대로 응답)
                {
                   "goalType": "TYPE_A 또는 TYPE_B 또는 TYPE_D",
                   "raceCourse": "레이싱 컨셉 코스명 한국어로",
                   "typeSpecificData": {
                     "TYPE_A이면": {"start_value": 숫자, "target_value": 숫자, "current_value": start_value와동일, "unit": "단위", "direction": "DECREASE 또는 INCREASE"},
                     "TYPE_B이면": {"target_total": 숫자, "current_total": 0, "unit": "단위"},
                     "TYPE_D이면": {"target_days": 숫자, "success_days": 0, "current_streak": 0}
                   }
                }

                타입 판단 기준:
                - TYPE_A: 특정 수치 달성
                - TYPE_B: 총량 누적
                - TYPE_D: 습관 반복

                반드시 JSON만 출력 (``` 금지)
                """, userGoal, userContext);

        return callAi(prompt);
    }

    //액션 생성
    public String generateActions(String goalTitle, String goalType, String typeDataJson, String userContext) {
        String prompt = String.format("""
                목표에 맞는 구체적인 일일 행동(액션) 2~3개를 설계해주세요.
                반드시 JSON만 응답하세요.

                목표: "%s"
                목표 타입: %s
                목표 데이터: %s
                사용자 상황: %s

                응답 형식:
                {
                  "actions": [
                    {
                      "title": "액션명",
                      "description": "설명",
                      "verificationGuide": "인증 방법",
                      "recurrenceRule": "DAILY 또는 WEEKLY",
                      "difficultyLevel": 1~5
                    }
                  ]
                }

                규칙:
                - 실행 가능해야 함
                - 레이싱 컨셉 유지
                - 한국어
                - JSON만 출력
                - ``` 금지
                """, goalTitle, goalType, typeDataJson, userContext);

        return callAi(prompt);
    }

    //체크인 피드백 생성
    public String generateCheckinFeedback(String actionTitle, int streak) {
        String prompt = String.format("""
                레이서가 오늘 액션을 완주했습니다!
                다음내용을 "한국어"로만 대답해주세요!

                조건:
                - 레이싱 컨셉
                - 이모지 포함
                - 무조건 한국어로만 대답해주세요(특별한 경우 영어 사용가능 , 한자는 절대로 금지)
                - 5줄 내외로 사용자의 상황과 진행한 체크인 행동에 대한 조언 및 피드백 
             

                완주한 액션: %s
                연속 완주: %d일
                """, actionTitle, streak);

        return callAi(prompt);
    }

    // 실패 패턴 분석 + 액션 재설계 (기존 목표 유지)
    public String analyzeAndRedesignActions(
            String username,
            int consecutiveFailures,
            List<String> goalTitles,
            List<String> failingActionTitles,
            int energy
    ) {
        String prompt = String.format("""
            레이서가 기존 목표를 달성하지 못하고 있습니다.
            기존 목표는 유지하되, 더 달성하기 쉬운 행동(액션)으로 재설계해주세요.
            반드시 JSON만 응답하세요. 마크다운 없이 순수 JSON만.

            레이서 정보:
            - 이름: %s
            - 연속 실패 횟수: %d회
            - 현재 에너지: %d
            - 유지할 목표들: %s
            - 실패 중인 액션들: %s

            응답 형식:
            {
              "analysisContent": "실패 원인 분석 2~3문장 (왜 이 액션들이 어려웠는지)",
              "redesignedActions": [
                {
                  "originalActionTitle": "기존 액션명 (실패한 액션)",
                  "newActionTitle": "재설계된 새 액션명",
                  "newActionDescription": "새 액션 설명",
                  "newVerificationGuide": "인증 방법",
                  "newRecurrenceRule": "DAILY 또는 WEEKLY",
                  "newDifficultyLevel": 1~3,
                  "aiReasoning": "왜 이렇게 바꿨는지 이유"
                }
              ]
            }

            재설계 규칙:
            - 기존 목표 방향성은 유지 (목표 자체를 바꾸지 말 것)
            - 기존 액션보다 확실히 쉽고 작게 만들 것
            - 난이도는 반드시 1~3 사이로 (기존보다 낮게)
            - 예시: "매일 1시간 운동" → "매일 10분 스트레칭"
            - 레이싱 컨셉 유지
            - 한국어로만
            - JSON만 출력 (``` 금지)
            """,
                username,
                consecutiveFailures,
                energy,
                String.join(", ", goalTitles),
                String.join(", ", failingActionTitles)
        );

        return callAi(prompt);
    }

}
