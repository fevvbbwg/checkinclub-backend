package com.checkinclub.checkinclub_back.domain.personal.checkin.service;


import com.checkinclub.checkinclub_back.domain.personal.action.entity.Action;
import com.checkinclub.checkinclub_back.domain.personal.action.enums.ActionStatus;
import com.checkinclub.checkinclub_back.domain.personal.action.repository.ActionRepository;
import com.checkinclub.checkinclub_back.domain.personal.checkin.dto.request.CheckInRequest;
import com.checkinclub.checkinclub_back.domain.personal.checkin.dto.response.CheckInResponse;
import com.checkinclub.checkinclub_back.domain.personal.checkin.entity.CheckIn;
import com.checkinclub.checkinclub_back.domain.personal.checkin.repository.CheckInRepository;
import com.checkinclub.checkinclub_back.domain.personal.goal.entity.Goal;
import com.checkinclub.checkinclub_back.domain.personal.goal.repository.GoalRepository;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import com.checkinclub.checkinclub_back.infra.ai.service.AiService;
import com.checkinclub.checkinclub_back.infra.ollama.OllamaAIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class CheckInService {

    private final CheckInRepository checkInRepository;
    private final ActionRepository actionRepository;
    private final GoalRepository goalRepository;
    private final UserRepository userRepository;
    private final OllamaAIService aiService;


    @Transactional
    public CheckInResponse doCheckIn(Long actionId , Long userId, CheckInRequest request) {
        Action action = actionRepository.findById(actionId)
                .orElseThrow(() -> new RuntimeException("액션을 찾을 수 없습니다."));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

        checkInRepository.findByActionIdAndCheckinDate(actionId, LocalDate.now())
                .ifPresent( c -> {
                    throw new RuntimeException("오늘 이미 완주했어요 ! 내일 또 달려요!");
                });

        String aiFeedback = generateFeedback(action);

        CheckIn checkIn = CheckIn.builder()
                .action(action)
                .user(user)
                .valueReported(request != null ? request.getValueReported() : null)
                .note(request != null ? request.getNote() : null)
                .proofImageUrl(request != null ? request.getProofImageUrl() : null)
                .aiFeedback(aiFeedback)
                .build();

        checkInRepository.save(checkIn);

        action.recordCheckIn(true);
        action.setNextCheckinDue(
                LocalDateTime.now().plusDays(1).withHour(23).withMinute(59).withSecond(0));
                actionRepository.save(action);

        recalculateGoalRate(action.getGoal());

        user.completeRace(10L);
        userRepository.save(user);

        log.info("-----------------체크인 완료!! : {} -> {}일 연속-----------------", action.getTitle(), action.getCurrentStreak());

        return CheckInResponse.builder()
                .checkInId(checkIn.getId())
                .actionTitle(action.getTitle())
                .aiFeedback(aiFeedback)
                .currentStreak(action.getCurrentStreak())
                .distanceEarned(10L)
                .goalCompletionRate(action.getGoal().getCompletionRate())
                .build();

    }

    public void recalculateGoalRate(Goal goal) {
        try {
            Map<String, Object> data = goal.getTypeSpecificData();
            BigDecimal rate = switch (goal.getGoalType()) {
                case TYPE_A -> calcTypeA(data);
                case TYPE_B -> calcTypeB(data);
                case TYPE_D -> calcTypeD(goal);
                default -> BigDecimal.ZERO;
            };
            goal.updateCompletionRate(rate.setScale(1, RoundingMode.HALF_UP));
            goalRepository.save(goal);
            log.debug("-----------------달성률 업데이트: {} → {}%-----------------", goal.getTitle(), goal.getCompletionRate());
        } catch (Exception e) {
            log.warn("-----------------달성률 재계산 실패: {}-----------------", e.getMessage());
        }
    }

    private BigDecimal calcTypeA(Map<String, Object> data) {
        double start = toDouble(data.get("start_value"));
        double target = toDouble(data.get("target_value"));
        double current = toDouble(data.get("current_value"));
        if (start == target) return BigDecimal.ZERO;
        String dir = String.valueOf(data.getOrDefault("direction", "DECREASE"));
        double rate = "DECREASE".equals(dir)
                ? (start - current) / (start - target) * 100
                : (current - start) / (target - start) * 100;
        return BigDecimal.valueOf(rate);
    }

    private BigDecimal calcTypeB(Map<String, Object> data) {
        double targetTotal = toDouble(data.get("target_total"));
        double currentTotal = toDouble(data.get("current_total"));
        if (targetTotal == 0) return BigDecimal.ZERO;
        return BigDecimal.valueOf(currentTotal / targetTotal * 100);
    }

    private BigDecimal calcTypeD(Goal goal) {
        int targetDays = toInt(goal.getTypeSpecificData().get("target_days"), 30);
        List<Action> actions = actionRepository.findByGoalIdAndStatus(
                goal.getId(), ActionStatus.ACTIVE
        );
        int totalSuccess = actions.stream().mapToInt(Action::getSuccessfulCheckins).sum();
        return BigDecimal.valueOf((double) totalSuccess / targetDays * 100);
    }

    private String generateFeedback(Action action) {
        try {
            return aiService.generateCheckinFeedback(
                    action.getTitle(),
                    action.getCurrentStreak() + 1
            );
        } catch (Exception e) {
            log.warn("-----------------AI 피드백 생성 실패: {}-----------------", e.getMessage());
            return "오늘도 완주! 계속 달려요 ";
        }
    }

    private double toDouble(Object val) {
        if (val == null) return 0.0;
        if (val instanceof Number n) return n.doubleValue();
        try { return Double.parseDouble(val.toString()); } catch (Exception e) { return 0.0; }
    }

    private int toInt(Object val, int defaultVal) {
        if (val == null) return defaultVal;
        if (val instanceof Number n) return n.intValue();
        try { return Integer.parseInt(val.toString()); } catch (Exception e) { return defaultVal; }
    }
}