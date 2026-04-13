package com.checkinclub.checkinclub_back.domain.personal.checkin.service;

import com.checkinclub.checkinclub_back.domain.personal.action.entity.Action;
import com.checkinclub.checkinclub_back.domain.personal.action.enums.ActionKind;
import com.checkinclub.checkinclub_back.domain.personal.checkin.dto.request.CheckInRequest;
import com.checkinclub.checkinclub_back.domain.personal.checkin.dto.response.CheckInFeedResponse;
import com.checkinclub.checkinclub_back.domain.personal.checkin.dto.response.CheckInResponse;
import com.checkinclub.checkinclub_back.domain.personal.checkin.entity.CheckIn;
import com.checkinclub.checkinclub_back.domain.personal.checkin.entity.DailyCheckinTask;
import com.checkinclub.checkinclub_back.domain.personal.checkin.enums.CheckInStatus;
import com.checkinclub.checkinclub_back.domain.personal.checkin.repository.CheckInRepository;
import com.checkinclub.checkinclub_back.domain.personal.checkin.repository.DailyCheckinTaskRepository;
import com.checkinclub.checkinclub_back.domain.personal.goal.enums.GoalType;
import com.checkinclub.checkinclub_back.domain.personal.goal.service.GoalProgressService;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import com.checkinclub.checkinclub_back.infra.ollama.OllamaAIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.checkinclub.checkinclub_back.domain.personal.action.enums.ActionKind;
import com.checkinclub.checkinclub_back.domain.personal.checkin.dto.response.CheckInFeedResponse;
import java.util.List;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class CheckInService {

    private final CheckInRepository checkInRepository;
    private final DailyCheckinTaskRepository dailyCheckinTaskRepository;
    private final DailyCheckinTaskService dailyCheckinTaskService;
    private final UserRepository userRepository;
    private final GoalProgressService goalProgressService;
    private final OllamaAIService aiService;

    public CheckInResponse doCheckIn(Long taskId, Long userId, CheckInRequest request) {
        DailyCheckinTask task = dailyCheckinTaskService.getTask(taskId);
        validateTaskOwner(task, userId);
        validateTaskNotCompleted(taskId, task);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다."));

        Action action = task.getAction();
        validateMeasurementInput(action, request);

        String aiFeedback = generateFeedback(action);

        CheckIn checkIn = createCheckIn(task, action, user, request, aiFeedback);
        CheckIn savedCheckIn = checkInRepository.save(checkIn);

        task.complete();
        dailyCheckinTaskRepository.save(task);

        action.recordCheckIn(true);
        updateActionAfterCheckIn(action);

        if (action.getKind() == ActionKind.MEASUREMENT) {
            goalProgressService.applyMeasurementValue(action, request.getValueReported());
        }

        if (action.getGoal() != null && action.getGoal().getGoalType() == GoalType.TYPE_D) {
            goalProgressService.handleTypeDSuccessIfDailyGoalCompleted(
                    action.getGoal(),
                    userId,
                    task.getTaskDate()
            );
        } else {
            goalProgressService.recalculateGoalRate(action.getGoal());
        }

        rewardUser(user);

        log.info("체크인 완료: {} -> {}일 연속", action.getTitle(), action.getCurrentStreak());

        return CheckInResponse.builder()
                .checkInId(savedCheckIn.getId())
                .taskId(task.getId())
                .actionTitle(action.getTitle())
                .actionKind(action.getKind().name())
                .aiFeedback(aiFeedback)
                .currentStreak(action.getCurrentStreak())
                .distanceEarned(savedCheckIn.getDistanceEarned())
                .goalCompletionRate(action.getGoal().getCompletionRate())
                .build();
    }

    private void validateTaskOwner(DailyCheckinTask task, Long userId) {
        if (!task.getUser().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인의 체크인 항목만 수행할 수 있습니다.");
        }
    }

    private void validateTaskNotCompleted(Long taskId, DailyCheckinTask task) {
        if (task.isCompleted()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "이미 완료한 체크인입니다.");
        }

        checkInRepository.findByTaskId(taskId)
                .ifPresent(c -> {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "이미 완료한 체크인입니다.");
                });
    }

    private void validateMeasurementInput(Action action, CheckInRequest request) {
        if (action.getKind() != ActionKind.MEASUREMENT) {
            return;
        }

        if (request == null || request.getValueReported() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "측정형 체크인은 valueReported가 필요합니다.");
        }
    }

    private CheckIn createCheckIn(
            DailyCheckinTask task,
            Action action,
            User user,
            CheckInRequest request,
            String aiFeedback
    ) {
        return CheckIn.builder()
                .task(task)
                .action(action)
                .user(user)
                .valueReported(request != null ? request.getValueReported() : null)
                .note(request != null ? request.getNote() : null)
                .proofImageUrl(request != null ? request.getProofImageUrl() : null)
                .aiFeedback(aiFeedback)
                .status(CheckInStatus.VERIFIED)
                .distanceEarned(10L)
                .build();
    }

    private void updateActionAfterCheckIn(Action action) {
        action.setNextCheckinDue(
                java.time.LocalDateTime.now()
                        .plusDays(1)
                        .withHour(23)
                        .withMinute(59)
                        .withSecond(0)
        );
    }

    private void rewardUser(User user) {
        user.completeRace(10L);
        userRepository.save(user);
    }

    private String generateFeedback(Action action) {
        try {
            return aiService.generateCheckinFeedback(
                    action.getTitle(),
                    action.getCurrentStreak() + 1
            );
        } catch (Exception e) {
            log.warn("AI 피드백 생성 실패: {}", e.getMessage());
            return "오늘도 완주! 계속 달려요";
        }
    }
    @Transactional(readOnly = true)
    public List<CheckInFeedResponse> getCheckInHistory(Long userId) {
        return checkInRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(CheckInFeedResponse::from)
                .toList();
    }
    @Transactional(readOnly = true)
    public List<CheckInFeedResponse> getCheckInFeed(Long userId, String filter) {
        List<CheckIn> checkIns;

        if (filter == null || filter.isBlank() || filter.equalsIgnoreCase("ALL")) {
            checkIns = checkInRepository.findByUserIdOrderByCreatedAtDesc(userId);
        } else {
            ActionKind kind = ActionKind.valueOf(filter.toUpperCase());
            checkIns = checkInRepository.findByUserIdAndAction_KindOrderByCreatedAtDesc(userId, kind);
        }

        return checkIns.stream()
                .map(CheckInFeedResponse::from)
                .toList();
    }

}