package com.checkinclub.checkinclub_back.infra.ollama;

import com.checkinclub.checkinclub_back.domain.personal.goal.entity.Goal;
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
            목표에 맞는 구체적인 행동(액션) 2~3개를 설계해주세요.
            반드시 JSON만 응답하세요. 마크다운 없이 순수 JSON만.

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
                  "recurrenceRule": "DAILY",
                  "difficultyLevel": 1~5,
                  "kind": "EXECUTION 또는 MEASUREMENT"
                }
              ]
            }

             필수 규칙:
            - 모든 액션은 반드시 DAILY (매일 인증)
            - recurrenceRule은 항상 DAILY 고정
            - MEASUREMENT 액션도 매일 인증 가능한 형태로 설계
            - EXECUTION: 노력 행동 (걷기, 식단 기록)
            - MEASUREMENT: 매일 결과 확인 (얼마나 목표에 가까워지고 있는지를 측정하는 행동 예)매일 체중 기록, 매일 공부 시간 기록)
            - MEASUREMENT 액션 최소 1개 필수 포함
            - 전체 액션 수는 2~3개
            - 모두 매일 할 수 있는 현실적인 행동
            - 레이싱 컨셉 유지
            - 한국어로만
            - JSON만 출력 (``` 금지)
            
            무조건 지켜주세요 !
            1.	모든 액션은 매일 체크인 가능한 행동이어야 한다
            2.	모든 액션은 오늘 했는지/안 했는지 판단 가능해야 한다
            3.	행동은 작고 현실적이어야 한다
            4.	측정형 액션도 매일 기록 가능한 형태여야 한다
            5.	“주 3회”, “주 2회”, “주간”, “월간” 표현 금지
            6.	하나의 Goal당 액션 수는 2~3개 제한

            예시 (다이어트):
            EXECUTION: "매일 30분 걷기" → 걷기 완료 사진
            EXECUTION: "저녁 식단 기록" → 식단 사진 1장
            MEASUREMENT: "매일 체중 기록" → 체중 수치 입력
            """, goalTitle, goalType, typeDataJson, userContext);

        return callAi(prompt);
    }

    // 추가 설문 생성
    public String generateAdditionalSurvey(
            String goalTitle,
            String lifestyle,
            String availableTime,
            String hardTime,
            String experienceLevel,
            String pastAttempt,
            String extraNote
    ) {
        String prompt = String.format("""
            사용자의 목표와 기본 상황을 보고, 더 정확한 행동 코스 설계를 위한
            추가 질문 2~3개를 만들어주세요.
            반드시 JSON만 응답하세요. 마크다운 없이 순수 JSON만.

            목표: "%s"
            직업: %s
            하루 가용 시간: %s
            힘든 시간대: %s
            경험 수준: %s
            과거 시도: %s
            추가 메모: %s

            응답 형식:
            {
              "questions": [
                {
                  "id": "q1",
                  "question": "질문 내용",
                  "options": ["선택지1", "선택지2", "선택지3"]
                }
              ]
            }

            규칙:
            - 질문은 2~3개만 (초과 금지)
            - 목표와 기본 설문을 분석해서 행동 설계에 꼭 필요한 것만 질문
            - 선택지는 2~4개
            - 선택지는 짧고 명확하게
            - 한국어로만
            - JSON만 출력 (``` 금지)

            예시 (다이어트 + 직장인 + 저녁 힘듦):
            Q1: "점심시간을 운동에 활용할 수 있나요?"
                → ["30분 가능", "1시간 가능", "불가능"]
            Q2: "식단 관리에서 가장 어려운 점은?"
                → ["야식", "회식", "불규칙한 식사", "간식"]
            Q3: "주말 운동은 가능한가요?"
                → ["가능", "가끔 가능", "불가능"]
            """,
                goalTitle,
                lifestyle,
                availableTime,
                hardTime,
                experienceLevel,
                pastAttempt,
                extraNote != null ? extraNote : "없음"
        );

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
            int energy,
            String contextSummary,
            String previousDesignSummary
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

        사용자 상황:
        %s

        이전 설계 기록:
        %s

        응답 형식:
        {
          "analysisContent": "실패 원인 분석 (이전 설계 기록과 사용자 상황 반영)",
          "redesignedActions": [
            {
              "originalActionTitle": "기존 액션명",
              "newActionTitle": "재설계된 새 액션명",
              "newActionDescription": "새 액션 설명",
              "newVerificationGuide": "인증 방법",
              "newRecurrenceRule": "DAILY",
              "newDifficultyLevel": 1~3,
              "kind": "EXECUTION 또는 MEASUREMENT",
              "aiReasoning": "왜 이렇게 바꿨는지 (이전 설계와 비교해서)",
              "expectedSuccessRate": 70
            }
          ]
        }

        재설계 규칙:
        - 이전 설계 기록을 반드시 참고해서 같은 실수 반복 금지
        - 사용자 힘든 시간대 피해서 설계
        - 기존 목표 방향성은 유지
        - 기존 액션보다 확실히 쉽고 작게
        - 난이도 반드시 1~3
        - 측정형(MEASUREMENT) 액션 최소 1개 포함
        - 모든 액션은 DAILY (매일 인증 가능)
        - MEASUREMENT도 매일 할 수 있게 설계
          예: "주 2회 체중 측정" → "매일 체중 기록"
        - MEASUREMENT 최소 1개 필수
        - 레이싱 컨셉 유지
        - 한국어로만
        - JSON만 출력 (``` 금지)
        """,
                username,
                consecutiveFailures,
                energy,
                String.join(", ", goalTitles),
                String.join(", ", failingActionTitles),
                contextSummary,
                previousDesignSummary
        );

        return callAi(prompt);
    }

    private String buildRecommendationPrompt(Goal goal, String mode, Long taskId, String reason) {
        return """
        당신은 CheckInClub의 AI 감독관입니다.
        반드시 JSON만 응답하세요. 마크다운 없이 순수 JSON만.

        목표: %s
        설명: %s
        모드: %s
        실패한 taskId: %s
        실패 이유: %s

        응답 형식:
        {
          "analysisContent": "실패 원인 분석",
          "triggerReason": "실패 이유 요약",
          "recommendations": [
            {
              "recommendedTitle": "추천 액션 제목",
              "recommendedDescription": "추천 액션 설명",
              "recommendedRecurrenceRule": "DAILY",
              "aiReasoning": "왜 이렇게 추천하는지",
              "expectedSuccessRate": 78
            }
          ]
        }

        규칙:
        - recommendations는 1~3개
        - recommendedRecurrenceRule은 무조건 DAILY로 실천할 수 있는 행동
        - expectedSuccessRate는 0~100 숫자
        - 한국어만 사용
        - JSON만 출력
        """.formatted(
                goal.getTitle(),
                goal.getDescription(),
                mode,
                taskId,
                reason
        );
    }

    public String generateRecommendations(Goal goal, String mode, Long taskId, String reason) {
        String prompt = buildRecommendationPrompt(goal, mode, taskId, reason);
        return callAi(prompt);
    }
    /*
    public String generateDailyInspirationAdvice(String quote, String author, String nickname, int streak, int successRate) {
        String prompt = String.format("""
                사용자에게 오늘의 명언을 들려주고, 유저의 현재 성과를 실시간으로 반영하여 격려의 한마디를 해주세요.
                반드시 "레이싱 컨셉"을 유지하고, 200자 내외의 한국어로만 친근하게 대답하세요.

                오늘의 명언: "%s" (%s)
                레이서 닉네임: %s
                현재 연속 완주(Streak): %d일
                최근 주간 달성률: %d%%

                요구사항:
                - 명언의 의미를 레이서의 상황과 연결할 것
                - 스트릭이 높으면 칭찬하고, 낮으면 응원할 것
                - 이모지를 적절히 사용하여 생동감을 줄 것
                """, quote, author, nickname, streak, successRate);

        return callAi(prompt);
    }
     */
    public String generateDailyInspirationAdvice(String quote, String author, String nickname, int streak, int successRate) {
        String prompt = String.format("""
                당신은 'CheckInClub'의 열정적인 레이싱 감독관입니다.
                **반드시 모든 응답을 한국어로만 작성하세요. 영어를 절대 사용하지 마세요.**
                
                [오늘의 명언]: "%s" (%s)
                [레이서 정보]: 닉네임 %s, 스트릭 %d일, 주간 달성률 %d%%
                
                요구사항:
                1. 명언의 의미를 레이서의 현재 상황과 연결하여 한국어로 격려하세요.
                2. "풀악셀", "체커기", "피트인" 같은 레이싱 용어를 섞어 아주 열정적인 톤으로 말하세요.
                3. 친근한 한국어 구어체(~해요, ~보세요)를 사용하고 이모지를 3개 이상 넣어주세요.
                4. **명언이 영어라도 설명과 격려 멘트는 무조건 100%% 한국어로만 응답하세요.**
                """, quote, author, nickname, streak, successRate);

        return callAi(prompt);
    }
}
