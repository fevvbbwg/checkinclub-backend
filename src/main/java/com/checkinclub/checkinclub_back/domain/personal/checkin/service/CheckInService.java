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

import java.math.BigDecimal; // ⭐ BigDecimal 임포트 추가
import java.time.LocalDateTime;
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

        // 1. AI 피드백 생성 (레이싱 감독관 컨셉)
        String aiFeedback = generateFeedback(action);

        // 2. 주행거리 보상 계산 (연속 완주 보너스 포함)
        Long earnedDistance = calculateDistance(action.getCurrentStreak() + 1);

        // 3. 체크인 엔티티 생성 및 저장
        CheckIn checkIn = createCheckIn(task, action, user, request, aiFeedback, earnedDistance);
        CheckIn savedCheckIn = checkInRepository.save(checkIn);

        // 4. 오늘의 태스크 완료 처리
        task.complete();
        dailyCheckinTaskRepository.save(task);

        // 5. 액션 스태츠 업데이트 (Streak 증가 등)
        action.recordCheckIn(true);
        updateActionAfterCheckIn(action);

        // 6. 목표 진행률 반영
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

        // 7. 유저 경험치 및 주행거리 반영
        rewardUser(user, earnedDistance);

        log.info("체크인 완료: {} -> {}일 연속 완주, 주행거리 +{}km", action.getTitle(), action.getCurrentStreak(), earnedDistance);

        return CheckInResponse.builder()
                .checkInId(savedCheckIn.getId())
                .taskId(task.getId())
                .actionTitle(action.getTitle())
                .actionKind(action.getKind().name())
                .aiFeedback(aiFeedback)
                .currentStreak(action.getCurrentStreak())
                .distanceEarned(earnedDistance)
                // ⭐ 0 대신 BigDecimal.ZERO를 사용하고, null 체크 후 타입 변환 처리
                .goalCompletionRate(action.getGoal() != null ? action.getGoal().getCompletionRate() : BigDecimal.ZERO)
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
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "측정형 체크인은 측정값이 필요합니다.");
        }
    }

    /**
     * 주행거리 보상 계산기
     * 기본 10km + (연속 완주 일수 * 2) 보너스
     */
    private Long calculateDistance(int streak) {
        long baseDistance = 10L;
        long bonus = (long) (streak - 1) * 2;
        return baseDistance + bonus;
    }

    private CheckIn createCheckIn(
            DailyCheckinTask task,
            Action action,
            User user,
            CheckInRequest request,
            String aiFeedback,
            Long distanceEarned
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
                .distanceEarned(distanceEarned)
                .build();
    }

    private void updateActionAfterCheckIn(Action action) {
        action.setNextCheckinDue(
                LocalDateTime.now()
                        .plusDays(1)
                        .withHour(23)
                        .withMinute(59)
                        .withSecond(0)
        );
    }

    private void rewardUser(User user, Long distance) {
        // 유저의 전체 주행거리와 경험치를 업데이트
        user.completeRace(distance);
        userRepository.save(user);
    }

    private String generateFeedback(Action action) {
        try {
            // Ollama AI 서비스를 통해 레이싱 감독관 컨셉의 피드백 생성
            return aiService.generateCheckinFeedback(
                    action.getTitle(),
                    action.getCurrentStreak() + 1
            );
        } catch (Exception e) {
            log.warn("AI 피드백 생성 실패: {}", e.getMessage());
            return "체커 플래그가 보입니다! 완벽한 주행이었어요. 🏁";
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
            try {
                ActionKind kind = ActionKind.valueOf(filter.toUpperCase());
                checkIns = checkInRepository.findByUserIdAndAction_KindOrderByCreatedAtDesc(userId, kind);
            } catch (IllegalArgumentException e) {
                checkIns = checkInRepository.findByUserIdOrderByCreatedAtDesc(userId);
            }
        }

        return checkIns.stream()
                .map(CheckInFeedResponse::from)
                .toList();
    }
}