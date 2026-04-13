package com.checkinclub.checkinclub_back.domain.personal.aisupervisor.service;

import com.checkinclub.checkinclub_back.domain.personal.action.entity.Action;
import com.checkinclub.checkinclub_back.domain.personal.action.enums.ActionKind;
import com.checkinclub.checkinclub_back.domain.personal.action.enums.ActionStatus;
import com.checkinclub.checkinclub_back.domain.personal.action.repository.ActionRepository;
import com.checkinclub.checkinclub_back.domain.personal.aisupervisor.dto.request.AIRecommendationRequest;
import com.checkinclub.checkinclub_back.domain.personal.aisupervisor.dto.response.AIRecommendationResponse;
import com.checkinclub.checkinclub_back.domain.personal.aisupervisor.dto.response.UserReqAIRecommendationAIResult;
import com.checkinclub.checkinclub_back.domain.personal.aisupervisor.entity.AIIntervention;
import com.checkinclub.checkinclub_back.domain.personal.aisupervisor.entity.AIRecommendation;
import com.checkinclub.checkinclub_back.domain.personal.aisupervisor.repository.AIInterventionRepository;
import com.checkinclub.checkinclub_back.domain.personal.aisupervisor.repository.AIRecommendationRepository;
import com.checkinclub.checkinclub_back.domain.personal.goal.dto.response.GoalResponse;
import com.checkinclub.checkinclub_back.domain.personal.goal.entity.Goal;
import com.checkinclub.checkinclub_back.domain.personal.goal.repository.GoalRepository;
import com.checkinclub.checkinclub_back.domain.personal.goal.service.GoalService;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import com.checkinclub.checkinclub_back.infra.ollama.OllamaAIService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.checkinclub.checkinclub_back.domain.personal.aisupervisor.enums.InterventionType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AIRecommendationService {

    private final UserRepository userRepository;
    private final GoalRepository goalRepository;
    private final ActionRepository actionRepository;
    private final AIInterventionRepository interventionRepository;
    private final AIRecommendationRepository recommendationRepository;
    private final GoalService goalService;
    private final ObjectMapper objectMapper;
    private final OllamaAIService aiService;

    // 대기 중인 추천 목록 조회
    @Transactional(readOnly = true)
    public List<AIRecommendationResponse> getPendingRecommendations(Long userId) {
        List<AIRecommendation> recommendations =
                recommendationRepository.findByUserIdAndStatus(userId, "PENDING");

        log.info("-------------대기 중인 추천 조회: {} → {}개--------------", userId, recommendations.size());

        return recommendations.stream()
                .map(AIRecommendationResponse::from)
                .collect(Collectors.toList());
    }

    //추천 승인 → 기존 목표 유지 + 액션 재설계
    @Transactional
    public GoalResponse approveRecommendation(Long recommendationId, Long userId) {
        AIRecommendation recommendation = findAndValidate(recommendationId, userId);

        if (!"PENDING".equals(recommendation.getStatus())) {
            throw new RuntimeException("이미 처리된 추천이에요");
        }

        Goal goal = goalRepository.findById(recommendation.getOriginalGoalId())
                .orElseThrow(() -> new RuntimeException("목표를 찾을 수 없어요"));

        Action originalAction = null;
        if (recommendation.getOriginalActionId() != null) {
            originalAction = actionRepository.findById(recommendation.getOriginalActionId())
                    .orElseThrow(() -> new RuntimeException("기존 액션을 찾을 수 없어요"));
        }
        if (originalAction != null) {
            originalAction.setStatus(ActionStatus.REPLACED);
            actionRepository.save(originalAction);
        }

        if (resolveActionKind(originalAction) == ActionKind.MEASUREMENT) {
            boolean alreadyExists = actionRepository.existsByGoalIdAndUserIdAndKindAndStatus(
                    goal.getId(),
                    goal.getUser().getId(),
                    ActionKind.MEASUREMENT,
                    ActionStatus.ACTIVE
            );

            if (alreadyExists) {
                throw new RuntimeException("이미 활성화된 측정형 액션이 있어요");
            }
        }

        if (originalAction != null) {
            originalAction.setStatus(ActionStatus.REPLACED);
            actionRepository.save(originalAction);
        }

        Action newAction = Action.builder()
                .goal(goal)
                .user(goal.getUser())
                .title(recommendation.getRecommendedTitle())
                .description(recommendation.getRecommendedDescription())
                .verificationGuide(buildVerificationGuide(goal, originalAction))
                .recurrenceRule(
                        recommendation.getRecommendedRecurrenceRule() != null
                                ? recommendation.getRecommendedRecurrenceRule()
                                : "DAILY"
                )
                .difficultyLevel(resolveDifficultyLevel(originalAction))
                .kind(resolveActionKind(originalAction))
                .status(ActionStatus.ACTIVE)
                .nextCheckinDue(LocalDateTime.now().plusDays(1).withHour(23).withMinute(59).withSecond(0))
                .build();

        actionRepository.save(newAction);

        recommendation.setStatus("APPROVED");
        recommendation.setCreatedGoalId(goal.getId());
        recommendationRepository.save(recommendation);

        updateInterventionResponse(recommendation, "ACCEPTED");

        log.info("AI 추천 승인 완료: userId={}, recommendationId={}, oldActionId={}, newActionId={}",
                userId,
                recommendationId,
                originalAction != null ? originalAction.getId() : null,
                newAction.getId());

        return goalService.toGoalResponse(goal);
    }


    // 추천 거절
    @Transactional
    public void rejectRecommendation(Long recommendationId, Long userId) {

        AIRecommendation recommendation = findAndValidate(recommendationId, userId);

        if (!"PENDING".equals(recommendation.getStatus())) {
            throw new RuntimeException("이미 처리된 추천이에요");
        }

        recommendation.setStatus("REJECTED");
        recommendationRepository.save(recommendation);

        updateInterventionResponse(recommendation, "REJECTED");

        log.info("-------------------------추천 거절: {} → '{}'------------------",
                recommendation.getUser().getUsername(),
                recommendation.getRecommendedTitle()
        );
    }

    private AIRecommendation findAndValidate(Long recommendationId, Long userId) {
        AIRecommendation recommendation = recommendationRepository
                .findById(recommendationId)
                .orElseThrow(() -> new RuntimeException("추천을 찾을 수 없어요"));

        if (!recommendation.getUser().getId().equals(userId)) {
            throw new RuntimeException("접근 권한이 없어요");
        }

        return recommendation;
    }

    private void updateInterventionResponse(
            AIRecommendation recommendation, String response) {
        AIIntervention intervention = recommendation.getIntervention();
        if (intervention != null) {
            intervention.setUserResponse(response);
            interventionRepository.save(intervention);
        }
    }

    @Transactional
    public List<AIRecommendationResponse> createRecommendations(Long userId, AIRecommendationRequest request) {
        Goal goal = goalRepository.findById(request.getGoalId())
                .orElseThrow(() -> new RuntimeException("목표를 찾을 수 없어요"));

        if (!goal.getUser().getId().equals(userId)) {
            throw new RuntimeException("접근 권한이 없어요");
        }

        String mode = request.getMode() != null ? request.getMode() : "default";
        String reason = request.getReason();
        Long taskId = request.getTaskId();

        String aiRaw = aiService.generateRecommendations(goal, mode, taskId, reason);
        log.info("AI 추천 원본 응답: {}", aiRaw);

        try {
            String cleaned = aiRaw
                    .replaceAll("(?s)```json\\s*", "")
                    .replaceAll("```", "")
                    .trim();

            UserReqAIRecommendationAIResult aiResult =
                    objectMapper.readValue(cleaned, UserReqAIRecommendationAIResult.class);

            if (aiResult.getRecommendations() == null || aiResult.getRecommendations().isEmpty()) {
                throw new RuntimeException("AI 추천 결과가 비어 있어요");
            }

            AIIntervention intervention = AIIntervention.builder()
                    .user(goal.getUser())
                    .interventionType(com.checkinclub.checkinclub_back.domain.personal.aisupervisor.enums.InterventionType.RACE_COURSE_REDESIGN)
                    .triggerReason(
                            aiResult.getTriggerReason() != null
                                    ? aiResult.getTriggerReason()
                                    : (reason != null ? reason : "연속 실패")
                    )
                    .analysisContent(
                            aiResult.getAnalysisContent() != null
                                    ? aiResult.getAnalysisContent()
                                    : "최근 실패 패턴을 분석했어요."
                    )
                    .recommendationsCount(
                            aiResult.getRecommendations() != null
                                    ? aiResult.getRecommendations().size()
                                    : 1
                    )
                    .userResponse(null)
                    .wasSuccessful(false)
                    .build();

            interventionRepository.save(intervention);

            List<AIRecommendation> savedRecommendations = aiResult.getRecommendations().stream()
                    .map(item -> AIRecommendation.builder()
                            .intervention(intervention)
                            .user(goal.getUser())
                            .recommendedTitle(item.getRecommendedTitle())
                            .recommendedDescription(item.getRecommendedDescription())
                            .recommendedRecurrenceRule(
                                    item.getRecommendedRecurrenceRule() != null
                                            ? item.getRecommendedRecurrenceRule()
                                            : "DAILY"
                            )
                            .aiReasoning(item.getAiReasoning())
                            .expectedSuccessRate(item.getExpectedSuccessRate())
                            .originalGoalId(goal.getId())
                            .originalActionId(taskId)
                            .status("PENDING")
                            .build())
                    .map(recommendationRepository::save)
                    .toList();

            return savedRecommendations.stream()
                    .map(AIRecommendationResponse::from)
                    .toList();

        } catch (Exception e) {
            log.error("AI 추천 파싱 실패: {}", e.getMessage(), e);

            AIIntervention intervention = AIIntervention.builder()
                    .user(goal.getUser())
                    .analysisContent("최근 실패 패턴을 분석한 결과, 현재 액션 난이도가 높거나 실행 타이밍이 맞지 않을 수 있어요.")
                    .triggerReason(reason != null ? reason : "연속 실패")
                    .build();
            interventionRepository.save(intervention);

            AIRecommendation recommendation = AIRecommendation.builder()
                    .intervention(intervention)
                    .user(goal.getUser())
                    .recommendedTitle("더 짧고 쉬운 액션으로 변경")
                    .recommendedDescription("기존 액션을 10분 단위의 더 가벼운 행동으로 바꿔서 성공 경험을 먼저 쌓아요.")
                    .recommendedRecurrenceRule("DAILY")
                    .aiReasoning("실패 이유를 반영해 진입장벽을 낮춘 재설계안입니다.")
                    .expectedSuccessRate(new java.math.BigDecimal("78.00"))
                    .originalGoalId(goal.getId())
                    .originalActionId(taskId)
                    .status("PENDING")
                    .build();
            recommendationRepository.save(recommendation);

            return List.of(AIRecommendationResponse.from(recommendation));
        }
    }
    private String buildVerificationGuide(Goal goal, Action originalAction) {
        if (originalAction != null && originalAction.getVerificationGuide() != null) {
            return originalAction.getVerificationGuide();
        }
        return "완료 후 체크인";
    }

    private Integer resolveDifficultyLevel(Action originalAction) {
        if (originalAction == null || originalAction.getDifficultyLevel() == null) {
            return 2;
        }
        return Math.max(1, originalAction.getDifficultyLevel() - 1);
    }

    private ActionKind resolveActionKind(Action originalAction) {
        if (originalAction != null && originalAction.getKind() != null) {
            return originalAction.getKind();
        }
        return ActionKind.EXECUTION;
    }
}