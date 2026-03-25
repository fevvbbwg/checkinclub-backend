package com.checkinclub.checkinclub_back.domain.action.service;


import com.checkinclub.checkinclub_back.domain.action.dto.request.ActionCreateRequest;
import com.checkinclub.checkinclub_back.domain.action.dto.response.ActionResponse;
import com.checkinclub.checkinclub_back.domain.action.entity.Action;
import com.checkinclub.checkinclub_back.domain.action.enums.ActionStatus;
import com.checkinclub.checkinclub_back.domain.action.repository.ActionRepository;
import com.checkinclub.checkinclub_back.domain.goal.entity.Goal;
import com.checkinclub.checkinclub_back.domain.goal.repository.GoalRepository;
import com.checkinclub.checkinclub_back.domain.user.entity.User;
import com.checkinclub.checkinclub_back.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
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

    @Transactional
    public ActionResponse createAction(ActionCreateRequest request) {
        Goal goal = goalRepository.findById(request.getGoalId())
                .orElseThrow(() -> new IllegalArgumentException("목표를 찾을 수 없습니다."));

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        LocalDateTime nextDue = request.getNextCheckinDue();
        if (nextDue == null) {
            nextDue = LocalDateTime.now().plusDays(1).withHour(23).withMinute(59);
        }

        Action action = Action.builder()
                .goal(goal)
                .user(user)
                .title(request.getTitle())
                .description(request.getDescription())
                .recurrenceRule(request.getRecurrenceRule())
                .nextCheckinDue(nextDue)
                .verificationMethod(request.getVerificationMethod())
                .verificationGuide(request.getVerificationGuide())
                .difficultyLevel(request.getDifficultyLevel() != null ? request.getDifficultyLevel() : 1)
                .build();

        Action saved = actionRepository.save(action);

        log.info("새로운 액션 생성: {} (Action ID: {})", saved.getTitle(), saved.getId());

        return ActionResponse.from(saved);
    }

    public List<ActionResponse> getTodayActions(Long userId) {
        LocalDateTime deadline = LocalDateTime.now().plusDays(1).withHour(23).withMinute(59);
        List<Action> actions = actionRepository.findTodayActions(userId, deadline);
        return actions.stream()
                .map(ActionResponse::from)
                .collect(Collectors.toList());
    }

    public List<ActionResponse> getGoalActions(Long goalId) {
        List<Action> actions = actionRepository.findByGoalIdAndStatus(goalId, ActionStatus.ACTIVE);
        return actions.stream()
                .map(ActionResponse::from)
                .collect(Collectors.toList());
    }
}