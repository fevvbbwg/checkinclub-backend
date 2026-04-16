package com.checkinclub.checkinclub_back.domain.personal.action.service;

import com.checkinclub.checkinclub_back.domain.personal.action.dto.response.ActionDetailResponse;
import com.checkinclub.checkinclub_back.domain.personal.action.dto.response.ActionResponse;
import com.checkinclub.checkinclub_back.domain.personal.action.entity.Action;
import com.checkinclub.checkinclub_back.domain.personal.action.enums.ActionKind;
import com.checkinclub.checkinclub_back.domain.personal.action.enums.ActionStatus;
import com.checkinclub.checkinclub_back.domain.personal.action.repository.ActionRepository;
import com.checkinclub.checkinclub_back.domain.personal.checkin.dto.response.CheckInHistoryResponse;
import com.checkinclub.checkinclub_back.domain.personal.checkin.repository.CheckInRepository;
import com.checkinclub.checkinclub_back.domain.personal.goal.entity.Goal;
import com.checkinclub.checkinclub_back.domain.personal.goal.repository.GoalRepository;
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

    private static final String DEFAULT_EXECUTION_VERIFICATION = "CHECK_ONLY";
    private static final String DEFAULT_MEASUREMENT_VERIFICATION = "NUMERIC_ONLY";
    private static final String DAILY_RULE = "DAILY";

    private final ActionRepository actionRepository;
    private final GoalRepository goalRepository;
    private final CheckInRepository checkInRepository;
    private final ObjectMapper objectMapper;
    private final OllamaAIService aiService;

    @Transactional
    public List<ActionResponse> generateActions(Long goalId) {
        Goal goal = getGoal(goalId);

        List<Action> existing = actionRepository.findByGoalIdAndStatus(goalId, ActionStatus.ACTIVE);
        if (!existing.isEmpty()) {
            return existing.stream()
                    .map(ActionResponse::from)
                    .collect(Collectors.toList());
        }

        String typeDataJson = serializeTypeSpecificData(goal);

        String aiRaw = aiService.generateActions(
                goal.getTitle(),
                goal.getGoalType().name(),
                typeDataJson,
                "모든 액션은 DAILY 기반이어야 하고, 측정형 액션 1개 이상 포함하며, verificationMethod를 반드시 포함해."
        );

        List<Action> savedActions = parseAndSaveActions(aiRaw, goal);

        log.info("AI 액션 {}개 생성 완료: {}", savedActions.size(), goal.getTitle());

        return savedActions.stream()
                .map(ActionResponse::from)
                .collect(Collectors.toList());
    }

    public List<ActionResponse> getTodayActions(Long userId) {
        LocalDateTime deadline = LocalDateTime.now().plusDays(1).withHour(23).withMinute(59);
        List<Action> actions = actionRepository.findTodayActions(userId, deadline);

        return actions.stream()
                .map(ActionResponse::from)
                .collect(Collectors.toList());
    }

    public List<ActionResponse> getActionsByGoal(Long goalId) {
        return actionRepository.findByGoalIdAndStatus(goalId, ActionStatus.ACTIVE).stream()
                .map(ActionResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ActionDetailResponse getActionDetail(Long actionId, Long userId) {
        Action action = actionRepository.findById(actionId)
                .orElseThrow(() -> new RuntimeException("액션을 찾을 수 없어요"));

        if (!action.getUser().getId().equals(userId)) {
            throw new RuntimeException("접근 권한이 없어요");
        }

        boolean isDoneToday = checkInRepository
                .findByActionIdAndUserIdAndCheckinDate(actionId, userId, LocalDate.now())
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

    private Goal getGoal(Long goalId) {
        return goalRepository.findById(goalId)
                .orElseThrow(() -> new RuntimeException("목표를 찾을 수 없습니다."));
    }

    private String serializeTypeSpecificData(Goal goal) {
        try {
            return objectMapper.writeValueAsString(goal.getTypeSpecificData());
        } catch (JsonProcessingException e) {
            log.warn("typeSpecificData 직렬화 실패: {}", e.getMessage());
            return "{}";
        }
    }

    private List<Action> parseAndSaveActions(String aiRaw, Goal goal) {
        try {
            String cleaned = cleanAiJson(aiRaw);
            JsonNode root = objectMapper.readTree(cleaned);

            List<Action> saved = new ArrayList<>();
            boolean hasMeasurement = false;

            for (JsonNode actionNode : root.path("actions")) {
                Action action = buildActionFromAiNode(actionNode, goal);
                if (action.getKind() == ActionKind.MEASUREMENT) {
                    hasMeasurement = true;
                }
                saved.add(actionRepository.save(action));
            }

            if (!hasMeasurement) {
                log.warn("MEASUREMENT 액션 없음 → 기본 측정 액션 추가");
                saved.add(actionRepository.save(buildDefaultMeasurementAction(goal)));
            }

            return saved;
        } catch (Exception e) {
            log.warn("AI 액션 파싱 실패, 기본 액션 생성: {}", e.getMessage());
            return createFallbackActions(goal);
        }
    }

    private String cleanAiJson(String aiRaw) {
        return aiRaw
                .replaceAll("(?s)```json\\s*", "")
                .replaceAll("```", "")
                .trim();
    }

    private Action buildActionFromAiNode(JsonNode actionNode, Goal goal) {
        ActionKind kind = parseActionKind(actionNode.path("kind").asText("EXECUTION"));

        String title = actionNode.path("title").asText("오늘 실천하기");
        String description = actionNode.path("description").asText("");
        String verificationGuide = actionNode.path("verificationGuide").asText("완료 후 체크인");
        String verificationMethod = parseVerificationMethod(
                actionNode.path("verificationMethod").asText(null),
                kind
        );
        int difficultyLevel = actionNode.path("difficultyLevel").asInt(2);

        return Action.builder()
                .goal(goal)
                .user(goal.getUser())
                .title(title)
                .description(description)
                .verificationGuide(verificationGuide)
                .verificationMethod(verificationMethod)
                .recurrenceRule(DAILY_RULE)
                .difficultyLevel(difficultyLevel)
                .kind(kind)
                .nextCheckinDue(calculateInitialCheckinDue(goal))
                .build();
    }

    private ActionKind parseActionKind(String kindStr) {
        try {
            return ActionKind.valueOf(kindStr);
        } catch (IllegalArgumentException e) {
            log.warn("kind 파싱 실패, 기본값 EXECUTION 사용: {}", kindStr);
            return ActionKind.EXECUTION;
        }
    }

    private String parseVerificationMethod(String method, ActionKind kind) {
        if (method != null && !method.isBlank()) {
            return method;
        }
        return defaultVerificationMethod(kind);
    }

    private String defaultVerificationMethod(ActionKind kind) {
        return kind == ActionKind.MEASUREMENT
                ? DEFAULT_MEASUREMENT_VERIFICATION
                : DEFAULT_EXECUTION_VERIFICATION;
    }

    private List<Action> createFallbackActions(Goal goal) {
        List<Action> actions = new ArrayList<>();
        actions.add(actionRepository.save(buildDefaultExecutionAction(goal)));
        actions.add(actionRepository.save(buildDefaultMeasurementAction(goal)));
        return actions;
    }

    private Action buildDefaultExecutionAction(Goal goal) {
        return Action.builder()
                .goal(goal)
                .user(goal.getUser())
                .title(goal.getTitle() + " 실천하기")
                .description("목표 달성을 위한 오늘의 행동")
                .verificationGuide("완료 후 체크인 버튼을 눌러주세요")
                .verificationMethod(DEFAULT_EXECUTION_VERIFICATION)
                .recurrenceRule(DAILY_RULE)
                .difficultyLevel(2)
                .kind(ActionKind.EXECUTION)
                .nextCheckinDue(calculateInitialCheckinDue(goal))
                .build();
    }

    private Action buildDefaultMeasurementAction(Goal goal) {
        return Action.builder()
                .goal(goal)
                .user(goal.getUser())
                .title("오늘 결과 기록하기")
                .description("목표 진척을 확인할 수 있는 수치나 상태를 기록해보세요")
                .verificationGuide("수치 또는 상태를 입력해 주세요")
                .verificationMethod(DEFAULT_MEASUREMENT_VERIFICATION)
                .recurrenceRule(DAILY_RULE)
                .difficultyLevel(1)
                .kind(ActionKind.MEASUREMENT)
                .nextCheckinDue(calculateInitialCheckinDue(goal))
                .build();
    }

    private LocalDateTime calculateInitialCheckinDue(Goal goal) {
        if (goal.getWorkspace() != null && goal.getWorkspace().getStartDate() != null) {
            LocalDate startDate = goal.getWorkspace().getStartDate();
            if (startDate.isAfter(LocalDate.now())) {
                return startDate.atTime(23, 59, 0);
            }
        }
        return LocalDateTime.now()
                .plusDays(1)
                .withHour(23)
                .withMinute(59)
                .withSecond(0);
    }
}