package com.checkinclub.checkinclub_back.domain.personal.dashboard.service;

import com.checkinclub.checkinclub_back.domain.personal.action.dto.TodayActionDto;
import com.checkinclub.checkinclub_back.domain.personal.action.entity.Action;
import com.checkinclub.checkinclub_back.domain.personal.action.enums.ActionStatus;
import com.checkinclub.checkinclub_back.domain.personal.action.repository.ActionRepository;
import com.checkinclub.checkinclub_back.domain.personal.checkin.entity.CheckIn;
import com.checkinclub.checkinclub_back.domain.personal.checkin.repository.CheckInRepository;
import com.checkinclub.checkinclub_back.domain.personal.goal.dto.response.GoalResponse;
import com.checkinclub.checkinclub_back.domain.personal.goal.entity.Goal;
import com.checkinclub.checkinclub_back.domain.personal.goal.enums.GoalStatus;
import com.checkinclub.checkinclub_back.domain.personal.goal.repository.GoalRepository;
import com.checkinclub.checkinclub_back.domain.personal.goal.service.GoalService;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import com.checkinclub.checkinclub_back.domain.personal.dashboard.dto.DashboardResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class DashboardService {

    private final UserRepository userRepository;
    private final GoalRepository goalRepository;
    private final ActionRepository actionRepository;
    private final CheckInRepository checkInRepository;
    private final GoalService goalService;

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없어요"));

        List<Goal> activeGoals =
                goalRepository.findByUserIdAndStatus(userId, GoalStatus.GOAL_ACTIVE);

        List<Action> activeActions =
                actionRepository.findByUserIdAndStatus(userId, ActionStatus.ACTIVE);

        List<CheckIn> todayCheckIns =
                checkInRepository.findByUserIdAndCheckinDate(userId, LocalDate.now());

        Set<Long> doneIds = todayCheckIns.stream()
                .map(c -> c.getAction().getId())
                .collect(Collectors.toSet());

        List<TodayActionDto> todayActions = activeActions.stream()
                .map(action -> TodayActionDto.builder()
                        .actionId(action.getId())
                        .goalId(action.getGoal().getId())
                        .goalTitle(action.getGoal().getTitle())
                        .actionTitle(action.getTitle())
                        .verificationGuide(action.getVerificationGuide())
                        .currentStreak(action.getCurrentStreak())
                        .isDoneToday(doneIds.contains(action.getId()))
                        .difficultyLevel(action.getDifficultyLevel())
                        .build())
                .collect(Collectors.toList());

        long completedCount = todayActions.stream()
                .filter(TodayActionDto::getIsDoneToday).count();

        List<GoalResponse> goalResponses = activeGoals.stream()
                .map(goalService::toGoalResponse)
                .collect(Collectors.toList());

        return DashboardResponse.builder()
                .userId(userId)
                .username(user.getUsername())
                .nickname(user.getNickname())
                .vehicleName(user.getVehicleName())
                .vehicleLevel(user.getVehicleLevel())
                .totalDistance(user.getTotalDistance())
                .currentStreak(user.getCurrentStreak())
                .energy(user.getEnergy())
                .activeGoals(goalResponses)
                .todayActions(todayActions)
                .todayCompletedCount((int) completedCount)
                .todayTotalCount(todayActions.size())
                .build();
    }
}
