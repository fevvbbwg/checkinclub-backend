package com.checkinclub.checkinclub_back.domain.personal.action.service;


import com.checkinclub.checkinclub_back.domain.personal.action.dto.response.ActionDetailResponse;
import com.checkinclub.checkinclub_back.domain.personal.action.dto.response.ActionResponse;
import com.checkinclub.checkinclub_back.domain.personal.action.entity.Action;
import com.checkinclub.checkinclub_back.domain.personal.action.enums.ActionStatus;
import com.checkinclub.checkinclub_back.domain.personal.action.repository.ActionRepository;
import com.checkinclub.checkinclub_back.domain.personal.checkin.dto.response.CheckInHistoryResponse;
import com.checkinclub.checkinclub_back.domain.personal.checkin.repository.CheckInRepository;
import com.checkinclub.checkinclub_back.domain.personal.goal.entity.Goal;
import com.checkinclub.checkinclub_back.domain.personal.goal.repository.GoalRepository;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import com.checkinclub.checkinclub_back.infra.ai.service.AiService;
import com.checkinclub.checkinclub_back.infra.ollama.OllamaAIService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class ActionService {

    private final ActionRepository actionRepository;
    private final GoalRepository goalRepository;
    private final UserRepository userRepository;
    private final CheckInRepository checkInRepository;
    private final ObjectMapper objectMapper;
    private final OllamaAIService aiService;


@Transactional
public List<ActionResponse> generateActions(Long goalId) {
    Goal goal = goalRepository.findById(goalId)
            .orElseThrow(() -> new RuntimeException("목표를 찾을 수 없습니다."));

    List<Action> existing = actionRepository.findByGoalIdAndStatus(goalId, ActionStatus.ACTIVE);
    if(!existing.isEmpty()) {
        return existing.stream().map(this::toActionResponse).collect(Collectors.toList());
    }

    String typeDataJson = "{}";
    try {
        typeDataJson = objectMapper.writeValueAsString(goal.getTypeSpecificData());

    } catch (JsonProcessingException e ){
        log.warn("----------------typeSpecificData 직렬화 실패 : {}----------------" , e.getMessage());
    }

    String aiRaw = aiService.generateActions(
            goal.getTitle(),
            goal.getGoalType().name(),
            typeDataJson,
            " 현실적인 수준으로!"
    ) ;


    List<Action> savedActions = parseAndSaveActions(aiRaw, goal);
    log.info("----------------AI 감독관이 사용자 맞춤 액션 {}개 생성 완료  : {}---------------- " , savedActions.size() , goal.getTitle() );
    return savedActions.stream().map(this::toActionResponse).collect(Collectors.toList());

}

    public List<ActionResponse> getTodayActions(Long userId) {
        LocalDateTime deadline = LocalDateTime.now().plusDays(1).withHour(23).withMinute(59);
        List<Action> actions = actionRepository.findTodayActions(userId, deadline);
        return actions.stream()
                .map(ActionResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ActionResponse> getActionsByGoal(Long goalId) {
        return actionRepository.findByGoalIdAndStatus(goalId, ActionStatus.ACTIVE).stream()
                .map(this::toActionResponse)
                .collect(Collectors.toList());
    }

    private List<Action> parseAndSaveActions(String aiRaw, Goal goal) {
        List<Action> actions = new ArrayList<>();
        try {
            String cleaned = aiRaw
                    .replaceAll("(?s)```json\\s*", "")
                    .replaceAll("```", "")
                    .trim();

            JsonNode root = objectMapper.readTree(cleaned);
            for (JsonNode an : root.path("actions")) {
                actions.add(actionRepository.save(Action.builder()
                        .goal(goal)
                        .user(goal.getUser())
                        .title(an.path("title").asText("액션"))
                        .description(an.path("description").asText(""))
                        .verificationGuide(an.path("verificationGuide").asText("완료 후 체크인"))
                        .recurrenceRule(an.path("recurrenceRule").asText("DAILY"))
                        .difficultyLevel(an.path("difficultyLevel").asInt(2))
                        .nextCheckinDue(tomorrow())
                        .build()));
            }
        } catch (Exception e) {
            log.warn("----------------AI 액션 파싱 실패, 기본 액션 생성: {}----------------", e.getMessage());
            actions.add(actionRepository.save(Action.builder()
                    .goal(goal)
                    .user(goal.getUser())
                    .title(goal.getTitle() + " 실천하기")
                    .description("목표 달성을 위한 매일의 행동")
                    .verificationGuide("완료 후 체크인 버튼 클릭")
                    .recurrenceRule("DAILY")
                    .difficultyLevel(2)
                    .nextCheckinDue(tomorrow())
                    .build()));
        }
        return actions;
    }
    private LocalDateTime tomorrow() {
        return LocalDateTime.now().plusDays(1).withHour(23).withMinute(59).withSecond(0);
    }

    public ActionResponse toActionResponse(Action action) {
        return ActionResponse.builder()
                .actionId(action.getId())
                .goalId(action.getGoal().getId())
                .title(action.getTitle())
                .description(action.getDescription())
                .verificationGuide(action.getVerificationGuide())
                .recurrenceRule(action.getRecurrenceRule())
                .difficultyLevel(action.getDifficultyLevel())
                .currentStreak(action.getCurrentStreak())
                .successfulCheckins(action.getSuccessfulCheckins())
                .completionRate(action.getCompletionRate())
                .status(action.getStatus())
                .nextCheckinDue(action.getNextCheckinDue())
                .build();
    }

    @Transactional(readOnly = true)
    public ActionDetailResponse getActionDetail(Long actionId, Long userId) {
        Action action = actionRepository.findById(actionId)
                .orElseThrow(() -> new RuntimeException("액션을 찾을 수 없어요"));

        if (!action.getUser().getId().equals(userId)) {
            throw new RuntimeException("접근 권한이 없어요");
        }

        boolean isDoneToday = checkInRepository
                .findByActionIdAndCheckinDate(actionId, LocalDate.now())
                .isPresent();


        List<CheckInHistoryResponse> history = checkInRepository
                .findByActionIdOrderByCheckinDateDesc(actionId)
                .stream()
                .map(CheckInHistoryResponse::from)
                .collect(Collectors.toList());

        return ActionDetailResponse.builder()
                .actionId(action.getId())
                .goalId(action.getGoal().getId())
                .goalTitle(action.getGoal().getTitle())
                .title(action.getTitle())
                .description(action.getDescription())
                .verificationGuide(action.getVerificationGuide())
                .recurrenceRule(action.getRecurrenceRule())
                .difficultyLevel(action.getDifficultyLevel())
                .status(action.getStatus().name())
                .currentStreak(action.getCurrentStreak())
                .successfulCheckins(action.getSuccessfulCheckins())
                .totalCheckins(action.getTotalCheckins())
                .completionRate(action.getCompletionRate())
                .nextCheckinDue(action.getNextCheckinDue())
                .isDoneToday(isDoneToday)
                .checkInHistory(history)
                .build();
    }




}