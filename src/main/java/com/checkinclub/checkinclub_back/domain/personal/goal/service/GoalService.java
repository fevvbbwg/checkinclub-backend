//package com.checkinclub.checkinclub_back.domain.goal.service;
//
//import com.checkinclub.checkinclub_back.domain.action.entity.Action;
//import com.checkinclub.checkinclub_back.domain.action.enums.ActionStatus;
//import com.checkinclub.checkinclub_back.domain.action.repository.ActionRepository;
//import com.checkinclub.checkinclub_back.domain.goal.dto.request.GoalCreateRequest;
//import com.checkinclub.checkinclub_back.domain.goal.dto.response.GoalResponse;
//import com.checkinclub.checkinclub_back.domain.goal.entity.Goal;
//import com.checkinclub.checkinclub_back.domain.goal.enums.GoalStatus;
//import com.checkinclub.checkinclub_back.domain.goal.repository.GoalRepository;
//import com.checkinclub.checkinclub_back.domain.user.entity.User;
//import com.checkinclub.checkinclub_back.domain.user.repository.UserRepository;
//import com.checkinclub.checkinclub_back.global.exception.BusinessException;
//import com.checkinclub.checkinclub_back.global.exception.ErrorCode;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//@Transactional(readOnly = true)
//@Slf4j
//public class GoalService {
//
//    private final GoalRepository goalRepository;
//    private final UserRepository userRepository;
//    private final ActionRepository actionRepository;
//
//    @Transactional
//    public GoalResponse createGoal(GoalCreateRequest request) {
//        User user = userRepository.findById(request.getUserId())
//                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
//
//        Goal goal = Goal.builder()
//                .user(user)
//                .goalType(request.getGoalType())
//                .title(request.getTitle())
//                .description(request.getDescription())
//                .raceCourse(request.getRaceCourse())
//                .typeSpecificData(request.getTypeSpecificData())
//                .targetDate(request.getTargetDate())
//                .build();
//
//        Goal saved = goalRepository.save(goal);
//
//        log.info("새로운 레이스 생성: {} (Goal ID: {})", saved.getTitle(), saved.getId());
//
//        return GoalResponse.from(saved);
//    }
//
//    @Transactional
//    public GoalResponse startGoal(Long goalId) {
//
//        Goal goal = goalRepository.findById(goalId)
//                .orElseThrow(() -> BusinessException.raceException(
//                        ErrorCode.GOAL_NOT_FOUND,
//                        "해당 레이스를 찾을 수 없습니다. 코스를 다시 확인해주세요!"
//                ));
//
//        if (goal.getStatus() == GoalStatus.COMPLETED) {
//            throw BusinessException.raceException(
//                    ErrorCode.GOAL_ALREADY_COMPLETED,
//                    "이미 완주한 레이스입니다. 새로운 도전을 시작하세요!"
//            );
//        }
//
//        if (goal.getStatus() == GoalStatus.ACTIVE) {
//            log.info("이미 진행 중인 레이스: {} (Goal ID: {})", goal.getTitle(), goal.getId());
//            return GoalResponse.from(goal);
//        }
//        goal.setStatus(GoalStatus.ACTIVE);
//
//        List<Action> pausedActions = actionRepository.findByGoalIdAndStatus(
//                goalId, ActionStatus.PAUSED);
//
//        for (Action action : pausedActions) {
//            action.setStatus(ActionStatus.ACTIVE);
//            if (action.getNextCheckinDue() == null || action.getNextCheckinDue().isBefore(LocalDateTime.now())) {
//                action.setNextCheckinDue(LocalDateTime.now().plusDays(1).withHour(23).withMinute(59));
//            }
//
//            log.info("액션 재시작: {} → 다음 마감: {}",
//                    action.getTitle(), action.getNextCheckinDue());
//        }
//
//        actionRepository.saveAll(pausedActions);
//        User user = goal.getUser();
//        if (Boolean.TRUE.equals(user.getRecoveryMode())) {
//           user.setRecoveryMode(false);
////            user.setRecoveryAttempts(0);
//            userRepository.save(user);
//            log.info("복귀 모드 해제: {}", user.getUsername());
//        }
//
//        Goal savedGoal = goalRepository.save(goal);
//        log.info("레이스 재시작 완료: {} (Goal ID: {})", savedGoal.getTitle(), savedGoal.getId());
//
//        return GoalResponse.from(savedGoal);
//    }
//
//    @Transactional
//    public void pauseGoal(Long goalId) {
//        Goal goal = goalRepository.findById(goalId)
//                .orElseThrow(() -> new BusinessException(ErrorCode.GOAL_NOT_FOUND));
//
//        if (goal.getStatus() == GoalStatus.COMPLETED) {
//            throw BusinessException.raceException(
//                    ErrorCode.GOAL_ALREADY_COMPLETED,
//                    "이미 완주한 레이스는 일시정지할 수 없습니다!"
//            );
//        }
//
//        if (goal.getStatus() == GoalStatus.PAUSED) {
//            log.info("이미 일시정지된 레이스: {}", goal.getTitle());
//            return;
//        }
//
//        goal.setStatus(GoalStatus.PAUSED);
//
//        List<Action> activeActions = actionRepository.findByGoalIdAndStatus(
//                goalId, ActionStatus.ACTIVE);
//
//        activeActions.forEach(action -> {
//            action.setStatus(ActionStatus.PAUSED);
//            log.info("액션 일시정지: {}", action.getTitle());
//        });
//
//        actionRepository.saveAll(activeActions);
//        log.info("레이스 일시정지 완료: {}", goal.getTitle());
//    }
//
//    @Transactional
//    public GoalResponse completeGoal(Long goalId) {
//        Goal goal = goalRepository.findById(goalId)
//                .orElseThrow(() -> new BusinessException(ErrorCode.GOAL_NOT_FOUND));
//
//        if (goal.getStatus() == GoalStatus.COMPLETED) {
//            throw BusinessException.raceException(
//                    ErrorCode.GOAL_ALREADY_COMPLETED,
//                    "이미 완주한 레이스입니다!"
//            );
//        }
//        goal.setStatus(GoalStatus.COMPLETED);
//        goal.setCompletionRate(BigDecimal.valueOf(100));
//
//        List<Action> actions = actionRepository.findByGoalIdAndStatus(goalId, ActionStatus.ACTIVE);
//        actions.forEach(action -> action.setStatus(ActionStatus.COMPLETED));
//        actionRepository.saveAll(actions);
//
//        log.info("레이스 완주 처리: {}", goal.getTitle());
//
//        return GoalResponse.from(goal);
//    }
//    public GoalResponse getGoalById(Long goalId) {
//        Goal goal = goalRepository.findById(goalId)
//                .orElseThrow(() -> new BusinessException(ErrorCode.GOAL_NOT_FOUND));
//        return GoalResponse.from(goal);
//    }
//
//    public List<GoalResponse> getUserGoals(Long userId) {
//        List<Goal> goals = goalRepository.findByUserIdOrderByCreatedAtDesc(userId);
//        return goals.stream()
//                .map(GoalResponse::from)
//                .collect(Collectors.toList());
//    }
//
//    public List<GoalResponse> getActiveGoals(Long userId) {
//        List<Goal> goals = goalRepository.findByUserIdAndStatus(userId, GoalStatus.ACTIVE);
//        return goals.stream()
//                .map(GoalResponse::from)
//                .collect(Collectors.toList());
//    }
//
//    @Transactional
//    public void updateGoalStatus(Long goalId, GoalStatus status) {
//        Goal goal = goalRepository.findById(goalId)
//                .orElseThrow(() -> new IllegalArgumentException("목표를 찾을 수 없습니다."));
//
//        goal.setStatus(status);
//        log.info("레이스 상태 변경: {} → {}", goal.getTitle(), status);
//    }
//}
package com.checkinclub.checkinclub_back.domain.personal.goal.service;

import com.checkinclub.checkinclub_back.domain.personal.goal.dto.request.GoalCreateRequest;
import com.checkinclub.checkinclub_back.domain.personal.goal.dto.response.GoalResponse;
import com.checkinclub.checkinclub_back.domain.personal.goal.entity.Goal;
import com.checkinclub.checkinclub_back.domain.personal.goal.enums.GoalStatus;
import com.checkinclub.checkinclub_back.domain.personal.goal.enums.GoalType;
import com.checkinclub.checkinclub_back.domain.personal.goal.repository.GoalRepository;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import com.checkinclub.checkinclub_back.global.exception.BusinessException;
import com.checkinclub.checkinclub_back.global.exception.ErrorCode;
import com.checkinclub.checkinclub_back.infra.ai.service.AiService;
import com.checkinclub.checkinclub_back.infra.ollama.OllamaAIService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class GoalService {

    private final GoalRepository goalRepository;
    private final UserRepository userRepository;
    private final OllamaAIService aiService;
    private final ObjectMapper objectMapper = new ObjectMapper();


    @Transactional
    public GoalResponse createGoal(Long userId, GoalCreateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        String aiRaw = aiService.analyzeGoalType(
                request.getTitle(),
                request.getUserContext() != null ? request.getUserContext() : "정보 없음"
        );


        GoalType goalType = GoalType.TYPE_D;
        String raceCourse = request.getTitle() + " 그랑프리";
        Map<String, Object> typeSpecificData = Map.of(
                "target_days", 30, "success_days", 0, "current_streak", 0
        );

        try {
            String cleaned = aiRaw
                    .replaceAll("(?s)```json\\s*", "")
                    .replaceAll("```", "")
                    .trim();

            JsonNode node = objectMapper.readTree(cleaned);
            goalType = GoalType.valueOf(node.path("goalType").asText("TYPE_D"));
            raceCourse = node.path("raceCourse").asText(raceCourse);

            JsonNode dataNode = node.path("typeSpecificData");
            if (!dataNode.isMissingNode()) {
                typeSpecificData = objectMapper.convertValue(dataNode, Map.class);
            }

            log.info("--------------AI 감독관 분석 완료 -> {} -> {} --------------", request.getTitle(), goalType);

        } catch (Exception e) {
            log.warn("--------------AI 감독관 타입 분석 파싱 실패 , 기본값 TYPE_D(습관 지속형) 로 적용됨. : {} --------------" , e.getMessage());
        }

        Goal savedGoal = goalRepository.save(Goal.builder()
                .user(user)
                .goalType(goalType)
                .title(request.getTitle())
                .description(request.getDescription())
                .raceCourse(raceCourse)
                .typeSpecificData(typeSpecificData)
                .isAiGenerated(true)
                .targetDate(request.getTargetDate())
                .build());

        log.info("--------------사용자의 목표 생성 완료 !!! {} -> {}--------------", savedGoal.getTitle(), savedGoal.getGoalType());

        return toGoalResponse(savedGoal);
    }

    // [추가] 목표 수정 (PATCH)
    @Transactional
    public GoalResponse updateGoal(Long goalId, GoalCreateRequest request) {
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new BusinessException(ErrorCode.GOAL_NOT_FOUND));
        if (request.getTitle() != null) goal.setTitle(request.getTitle());
        if (request.getDescription() != null) goal.setDescription(request.getDescription());
        if (request.getTargetDate() != null) goal.setTargetDate(request.getTargetDate());
        return GoalResponse.from(goal);
    }

    // [추가] 목표 삭제 (Soft Delete)
    @Transactional
    public void deleteGoal(Long goalId) {
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new BusinessException(ErrorCode.GOAL_NOT_FOUND));
        goal.softDelete();
    }

    @Transactional(readOnly = true)
    public List<GoalResponse> getMyGoals(Long userId) {
        return goalRepository.findByUserId(userId).stream()
                .map(this::toGoalResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Goal findById(Long goalId) {
        return goalRepository.findById(goalId)
                .orElseThrow(() -> new RuntimeException("목표를 찾을 수 없어요"));
    }

    // [수정] 리스트 조회 (삭제된 항목 제외)
    public List<GoalResponse> getUserGoals(Long userId) {
        return goalRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .filter(goal -> goal.getStatus() != GoalStatus.DELETED)
                .map(GoalResponse::from)
                .collect(Collectors.toList());
    }

    public GoalResponse getGoalById(Long goalId) {
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new BusinessException(ErrorCode.GOAL_NOT_FOUND));
        if (goal.getStatus() == GoalStatus.DELETED) throw new BusinessException(ErrorCode.GOAL_NOT_FOUND);
        return GoalResponse.from(goal);
    }

    @Transactional
    public GoalResponse startGoal(Long goalId) {
        Goal goal = goalRepository.findById(goalId).orElseThrow(() -> new BusinessException(ErrorCode.GOAL_NOT_FOUND));
        goal.setStatus(GoalStatus.GOAL_ACTIVE);
        return GoalResponse.from(goal);
    }

    @Transactional
    public void pauseGoal(Long goalId) {
        Goal goal = goalRepository.findById(goalId).orElseThrow(() -> new BusinessException(ErrorCode.GOAL_NOT_FOUND));
        goal.setStatus(GoalStatus.PAUSED);
    }

    @Transactional
    public GoalResponse completeGoal(Long goalId) {
        Goal goal = goalRepository.findById(goalId).orElseThrow(() -> new BusinessException(ErrorCode.GOAL_NOT_FOUND));
        goal.setStatus(GoalStatus.COMPLETED);
        goal.setCompletionRate(BigDecimal.valueOf(100));
        return GoalResponse.from(goal);
    }

    public GoalResponse toGoalResponse(Goal goal) {
        return GoalResponse.builder()
                .goalId(goal.getId())
                .goalType(goal.getGoalType())
                .title(goal.getTitle())
                .description(goal.getDescription())
                .raceCourse(goal.getRaceCourse())
                .status(goal.getStatus())
                .completionRate(goal.getCompletionRate())
                .typeSpecificData(goal.getTypeSpecificData())
                .targetDate(goal.getTargetDate())
                .progressMessage(goal.getProgressMessage())
                .createdAt(goal.getCreatedAt())
                .build();
    }
}