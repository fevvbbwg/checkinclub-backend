package com.checkinclub.checkinclub_back.domain.personal.aisupervisor.service;

import com.checkinclub.checkinclub_back.domain.personal.action.entity.Action;
import com.checkinclub.checkinclub_back.domain.personal.action.enums.ActionStatus;
import com.checkinclub.checkinclub_back.domain.personal.action.repository.ActionRepository;
import com.checkinclub.checkinclub_back.domain.personal.aisupervisor.dto.response.AIRecommendationResponse;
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
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

        Long originalGoalId = recommendation.getOriginalGoalId();
        Long originalActionId = recommendation.getOriginalActionId();


        if (originalActionId != null) {
            Action originalAction = actionRepository.findById(originalActionId)
                    .orElseThrow(() -> new RuntimeException("기존 액션을 찾을 수 없어요"));
            originalAction.setStatus(ActionStatus.PAUSED);
            actionRepository.save(originalAction);
            log.info("------------------기존 액션 비활성화: {}--------------------", originalAction.getTitle());
        }

        Goal originalGoal = goalRepository.findById(originalGoalId)
                .orElseThrow(() -> new RuntimeException("목표를 찾을 수 없어요"));

        Action newAction = actionRepository.save(Action.builder()
                .goal(originalGoal)
                .user(originalGoal.getUser())
                .title(recommendation.getRecommendedTitle())
                .description(recommendation.getRecommendedDescription())
                .verificationGuide("완료 후 체크인")
                .recurrenceRule(
                        recommendation.getRecommendedRecurrenceRule() != null
                                ? recommendation.getRecommendedRecurrenceRule()
                                : "DAILY"
                )
                .difficultyLevel(2)
                .nextCheckinDue(
                        LocalDateTime.now().plusDays(1).withHour(23).withMinute(59)
                )
                .build()
        );

        recommendation.setStatus("APPROVED");
        recommendation.setCreatedGoalId(originalGoalId);
        recommendationRepository.save(recommendation);

        updateInterventionResponse(recommendation, "ACCEPTED");

        User user = recommendation.getUser();
        userRepository.save(user);

        log.info("----------------액션 재설계 완료: {} → 새 액션 '{}'---------------------",
                user.getUsername(), newAction.getTitle());


        return goalService.toGoalResponse(originalGoal);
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
}