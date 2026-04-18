package com.checkinclub.checkinclub_back.domain.personal.goal.service;

import com.checkinclub.checkinclub_back.domain.personal.action.enums.ActionKind;
import com.checkinclub.checkinclub_back.domain.personal.aiDesign.service.AIDesignHistoryService;
import com.checkinclub.checkinclub_back.domain.personal.checkin.dto.TodayTaskDto;
import com.checkinclub.checkinclub_back.domain.personal.checkin.dto.response.CheckInFeedResponse;
import com.checkinclub.checkinclub_back.domain.personal.checkin.entity.CheckIn;
import com.checkinclub.checkinclub_back.domain.personal.checkin.entity.DailyCheckinTask;
import com.checkinclub.checkinclub_back.domain.personal.checkin.enums.ActionTaskStatusType;
import com.checkinclub.checkinclub_back.domain.personal.checkin.repository.CheckInRepository;
import com.checkinclub.checkinclub_back.domain.personal.checkin.repository.DailyCheckinTaskRepository;
import com.checkinclub.checkinclub_back.domain.personal.goal.dto.GoalDayTaskItemDto;
import com.checkinclub.checkinclub_back.domain.personal.goal.dto.GoalHeatmapDayDto;
import com.checkinclub.checkinclub_back.domain.personal.goal.dto.request.GoalCreateRequest;
import com.checkinclub.checkinclub_back.domain.personal.goal.dto.response.*;
import com.checkinclub.checkinclub_back.domain.personal.goal.entity.Goal;
import com.checkinclub.checkinclub_back.domain.social.crew.entity.Crew;
import com.checkinclub.checkinclub_back.domain.personal.goal.enums.GoalStatus;
import com.checkinclub.checkinclub_back.domain.personal.goal.enums.GoalType;
import com.checkinclub.checkinclub_back.domain.personal.goal.repository.GoalRepository;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import com.checkinclub.checkinclub_back.domain.personal.userContext.dto.request.UserContextRequest;
import com.checkinclub.checkinclub_back.domain.personal.userContext.service.UserContextService;
import com.checkinclub.checkinclub_back.global.exception.BusinessException;
import com.checkinclub.checkinclub_back.global.exception.ErrorCode;
import com.checkinclub.checkinclub_back.infra.ollama.OllamaAIService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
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
    private final UserContextService userContextService;
    private final AIDesignHistoryService aiDesignHistoryService;
    private final DailyCheckinTaskRepository dailyCheckinTaskRepository;
    private final CheckInRepository checkInRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional
    public GoalResponse createGoal(Long userId, GoalCreateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        validateGoalPeriod(request.getStartDate(), request.getTargetDate());

        if (request.getLifestyle() != null) {
            UserContextRequest contextRequest = new UserContextRequest();
            contextRequest.setLifestyle(request.getLifestyle());
            contextRequest.setAvailableTime(request.getAvailableTime());
            contextRequest.setHardTime(request.getHardTime());
            contextRequest.setExperienceLevel(request.getExperienceLevel());
            contextRequest.setPastAttempt(request.getPastAttempt());
            contextRequest.setMotivation(request.getMotivation());
            contextRequest.setExtraNote(request.getExtraNote());
            userContextService.saveOrUpdate(userId, contextRequest);
        }

        String contextSummary = userContextService.getPromptSummary(userId);
        String fullContext = contextSummary;
        if (request.getUserContext() != null && !request.getUserContext().isBlank()) {
            fullContext += "\n추가 입력: " + request.getUserContext();
        }

        String aiRaw = aiService.analyzeGoalType(request.getTitle(), fullContext);

        GoalType goalType = GoalType.TYPE_D;
        String raceCourse = request.getTitle() + " 그랑프리";
        Map<String, Object> typeSpecificData = new HashMap<>(Map.of(
                "target_days", 30,
                "success_days", 0,
                "current_streak", 0
        ));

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

            log.info("AI 감독관 분석 완료 -> {} -> {}", request.getTitle(), goalType);
        } catch (Exception e) {
            log.warn("AI 감독관 타입 분석 파싱 실패, 기본값 TYPE_D 적용: {}", e.getMessage());
        }

        Goal savedGoal = goalRepository.save(
                Goal.builder()
                        .user(user)
                        .goalType(goalType)
                        .title(request.getTitle())
                        .description(request.getDescription())
                        .raceCourse(raceCourse)
                        .typeSpecificData(typeSpecificData)
                        .status(GoalStatus.GOAL_ACTIVE)
                        .isAiGenerated(true)
                        .startDate(request.getStartDate())
                        .targetDate(request.getTargetDate())
                        .completionRate(BigDecimal.ZERO)
                        .build()
        );

        Map<String, Object> aiOutputMap = new HashMap<>();
        aiOutputMap.put("goalType", goalType.name());
        aiOutputMap.put("raceCourse", raceCourse);
        aiOutputMap.put("typeSpecificData", typeSpecificData);

        aiDesignHistoryService.saveHistory(
                user,
                savedGoal,
                "INITIAL",
                aiOutputMap,
                "사용자 목표 기반 최초 코스 설계",
                null
        );

        log.info("사용자 목표 생성 완료 -> {} -> {}", savedGoal.getTitle(), savedGoal.getGoalType());

        return toGoalResponse(savedGoal);
    }

    @Transactional
    public GoalResponse createCrewGoal(Long userId, Crew crew, UserContextRequest surveyReq) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        if (surveyReq != null && surveyReq.getLifestyle() != null) {
            userContextService.saveOrUpdate(userId, surveyReq);
        }

        String contextSummary = userContextService.getPromptSummary(userId);
        String fullPrompt = "크루 공동 목표: [" + crew.getCrewGoal() + "]\n내 라이프스타일 맥락:\n" + contextSummary;
        String aiRaw = aiService.analyzeGoalType(crew.getCrewGoal(), fullPrompt);

        GoalType goalType = GoalType.TYPE_A;
        String raceCourse = crew.getName() + " 코스";
        Map<String, Object> typeSpecificData = new HashMap<>(Map.of(
                "target_days", 30,
                "success_days", 0,
                "current_streak", 0
        ));

        try {
            String cleaned = aiRaw.replaceAll("(?s)```json\\s*", "").replaceAll("```", "").trim();
            JsonNode node = objectMapper.readTree(cleaned);
            goalType = GoalType.valueOf(node.path("goalType").asText("TYPE_A"));
            raceCourse = node.path("raceCourse").asText(raceCourse);
            JsonNode dataNode = node.path("typeSpecificData");
            if (!dataNode.isMissingNode()) {
                typeSpecificData = objectMapper.convertValue(dataNode, Map.class);
            }
        } catch (Exception e) {
            log.warn("AI 프롬프트 파싱 실패 기본적용: {}", e.getMessage());
        }

        LocalDate fallbackStartDate = crew.getStartDate() != null ? crew.getStartDate() : LocalDate.now();
        LocalDate fallbackEndDate = crew.getEndDate() != null ? crew.getEndDate() : LocalDate.now().plusDays(30);

        Goal savedGoal = goalRepository.save(
                Goal.builder()
                        .user(user)
                        .workspace(crew)
                        .goalType(goalType)
                        .title("[" + crew.getName() + "] 연동 미션")
                        .description(crew.getCrewGoal() + " 달성을 위해 코치가 짜준 설계")
                        .raceCourse(raceCourse)
                        .typeSpecificData(typeSpecificData)
                        .status(GoalStatus.GOAL_ACTIVE)
                        .isAiGenerated(true)
                        .startDate(fallbackStartDate)
                        .targetDate(fallbackEndDate)
                        .completionRate(BigDecimal.ZERO)
                        .build()
        );

        Map<String, Object> aiOutputMap = new HashMap<>();
        aiOutputMap.put("goalType", goalType.name());
        aiOutputMap.put("raceCourse", raceCourse);
        aiOutputMap.put("typeSpecificData", typeSpecificData);

        aiDesignHistoryService.saveHistory(
                user, savedGoal, "INITIAL", aiOutputMap, "크루 공동 목표 기반 최초 코스 설계", null
        );

        return toGoalResponse(savedGoal);
    }

    @Transactional
    public GoalResponse updateGoal(Long goalId, GoalCreateRequest request) {
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new BusinessException(ErrorCode.GOAL_NOT_FOUND));

        if (request.getTitle() != null) goal.setTitle(request.getTitle());
        if (request.getDescription() != null) goal.setDescription(request.getDescription());
        if (request.getStartDate() != null) goal.setStartDate(request.getStartDate());
        if (request.getTargetDate() != null) goal.setTargetDate(request.getTargetDate());

        validateGoalPeriod(goal.getStartDate(), goal.getTargetDate());
        return toGoalResponse(goal);
    }

    @Transactional
    public void deleteGoal(Long goalId) {
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new BusinessException(ErrorCode.GOAL_NOT_FOUND));
        goal.softDelete();
    }

    public List<GoalResponse> getMyGoals(Long userId) {
        return goalRepository.findByUserId(userId).stream()
                .filter(goal -> goal.getStatus() != GoalStatus.DELETED)
                .map(this::toGoalResponse)
                .collect(Collectors.toList());
    }

    public List<GoalResponse> getTodayGoals(Long userId) {
        LocalDate today = LocalDate.now();
        return goalRepository.findByUserId(userId).stream()
                .filter(goal -> goal.getStatus() == GoalStatus.GOAL_ACTIVE)
                .filter(goal -> !today.isBefore(goal.getStartDate()) && !today.isAfter(goal.getTargetDate()))
                .map(this::toGoalResponse)
                .collect(Collectors.toList());
    }

    public Goal findById(Long goalId) {
        return goalRepository.findById(goalId)
                .orElseThrow(() -> new RuntimeException("목표를 찾을 수 없어요"));
    }

    public List<GoalResponse> getUserGoals(Long userId) {
        return goalRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .filter(goal -> goal.getStatus() != GoalStatus.DELETED)
                .map(this::toGoalResponse)
                .collect(Collectors.toList());
    }

    public GoalResponse getGoalById(Long goalId) {
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new BusinessException(ErrorCode.GOAL_NOT_FOUND));
        if (goal.getStatus() == GoalStatus.DELETED) throw new BusinessException(ErrorCode.GOAL_NOT_FOUND);
        return toGoalResponse(goal);
    }

    @Transactional
    public GoalResponse startGoal(Long goalId) {
        Goal goal = goalRepository.findById(goalId).orElseThrow(() -> new BusinessException(ErrorCode.GOAL_NOT_FOUND));
        goal.setStatus(GoalStatus.GOAL_ACTIVE);
        return toGoalResponse(goal);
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
        return toGoalResponse(goal);
    }

    public GoalResponse toGoalResponse(Goal goal) {
        return GoalResponse.builder()
                .goalId(goal.getId())
                .userId(goal.getUser().getId())
                .goalType(goal.getGoalType())
                .title(goal.getTitle())
                .description(goal.getDescription())
                .raceCourse(goal.getRaceCourse())
                .status(goal.getStatus())
                .isAiGenerated(goal.getIsAiGenerated())
                .completionRate(goal.getCompletionRate() != null ? goal.getCompletionRate() : BigDecimal.ZERO)
                .typeSpecificData(goal.getTypeSpecificData())
                .startDate(goal.getStartDate())
                .targetDate(goal.getTargetDate())
                .createdAt(goal.getCreatedAt())
                .daysRemaining(goal.getDaysRemaining())
                .progressMessage(goal.getProgressMessage())
                .dDayLabel(GoalResponse.buildDDayLabel(goal))
                .build();
    }

    public GoalCheckinsResponse getGoalCheckins(Long goalId, Long userId) {
        Goal goal = goalRepository.findById(goalId).orElseThrow(() -> new RuntimeException("목표를 찾을 수 없어요"));
        validateGoalOwner(goal, userId);

        List<DailyCheckinTask> todayTasks = dailyCheckinTaskRepository.findByGoalIdAndUserIdAndTaskDateOrderByCreatedAtAsc(goalId, userId, LocalDate.now());
        List<CheckIn> recentCheckins = checkInRepository.findTop10ByUserIdAndAction_Goal_IdOrderByCreatedAtDesc(userId, goalId);

        int todayCompletedCount = (int) todayTasks.stream().filter(task -> task.getStatus() == ActionTaskStatusType.COMPLETED).count();

        return GoalCheckinsResponse.builder()
                .goalId(goal.getId())
                .goalTitle(goal.getTitle())
                .goalType(goal.getGoalType().name())
                .completionRate(goal.getCompletionRate() != null ? goal.getCompletionRate().intValue() : 0)
                .daysRemaining(goal.getDaysRemaining())
                .progressMessage(goal.getProgressMessage())
                .todayCompletedCount(todayCompletedCount)
                .todayTotalCount(todayTasks.size())
                .todayTasks(todayTasks.stream().map(TodayTaskDto::from).toList())
                .recentCheckins(recentCheckins.stream().map(CheckInFeedResponse::from).toList())
                .build();
    }

    public GoalFeedResponse getGoalFeed(Long goalId, Long userId, String filter) {
        Goal goal = goalRepository.findById(goalId).orElseThrow(() -> new RuntimeException("목표를 찾을 수 없어요"));
        validateGoalOwner(goal, userId);

        List<CheckIn> checkIns;
        if (filter == null || filter.isBlank() || filter.equalsIgnoreCase("ALL")) {
            checkIns = checkInRepository.findByUserIdAndAction_Goal_IdOrderByCreatedAtDesc(userId, goalId);
        } else {
            ActionKind kind = ActionKind.valueOf(filter.toUpperCase());
            checkIns = checkInRepository.findByUserIdAndAction_Goal_IdAndAction_KindOrderByCreatedAtDesc(userId, goalId, kind);
        }

        return GoalFeedResponse.builder()
                .goalId(goal.getId())
                .goalTitle(goal.getTitle())
                .goalType(goal.getGoalType().name())
                .completionRate(goal.getCompletionRate() != null ? goal.getCompletionRate().intValue() : 0)
                .startDate(goal.getStartDate())
                .targetDate(goal.getTargetDate())
                .daysRemaining(goal.getDaysRemaining())
                .progressMessage(goal.getProgressMessage())
                .totalFeedCount(checkIns.size())
                .currentStreak(extractCurrentStreak(goal))
                .feedItems(checkIns.stream().map(CheckInFeedResponse::from).toList())
                .build();
    }

    public GoalHeatmapResponse getGoalHeatmap(Long goalId, Long userId) {
        Goal goal = goalRepository.findById(goalId).orElseThrow(() -> new RuntimeException("목표를 찾을 수 없어요"));
        validateGoalOwner(goal, userId);

        LocalDate startDate = goal.getStartDate();
        LocalDate endDate = goal.getTargetDate();
        List<DailyCheckinTask> tasks = dailyCheckinTaskRepository.findByGoalIdAndUserIdAndTaskDateBetweenOrderByTaskDateAsc(goalId, userId, startDate, endDate);
        Map<LocalDate, List<DailyCheckinTask>> grouped = tasks.stream().collect(Collectors.groupingBy(DailyCheckinTask::getTaskDate));

        List<GoalHeatmapDayDto> days = new ArrayList<>();
        LocalDate cursor = startDate;
        int completedDays = 0;

        while (!cursor.isAfter(endDate)) {
            List<DailyCheckinTask> dayTasks = grouped.getOrDefault(cursor, List.of());
            int total = dayTasks.size();
            int completed = (int) dayTasks.stream().filter(t -> t.getStatus() == ActionTaskStatusType.COMPLETED).count();
            int rate = total > 0 ? (int) Math.round((completed * 100.0) / total) : 0;

            if (total > 0 && rate == 100) completedDays++;

            days.add(GoalHeatmapDayDto.builder()
                    .date(cursor)
                    .totalTaskCount(total)
                    .completedTaskCount(completed)
                    .completionRate(rate)
                    .level(resolveHeatmapLevel(total, completed, cursor.isAfter(LocalDate.now())))
                    .future(cursor.isAfter(LocalDate.now()))
                    .build());
            cursor = cursor.plusDays(1);
        }

        return GoalHeatmapResponse.builder()
                .goalId(goal.getId())
                .goalTitle(goal.getTitle())
                .startDate(startDate)
                .endDate(endDate)
                .totalDays(days.size())
                .completedDays(completedDays)
                .days(days)
                .build();
    }

    @Transactional
    public void updateGoalProgress(Goal goal, CheckIn checkIn) {
        if (goal.getGoalType() == null) return;

        // 공통 로직: 체크인 완료 시 typeSpecificData 업데이트 (성공 횟수 등)
        Map<String, Object> data = new HashMap<>(goal.getTypeSpecificData());
        int successDays = ((Number) data.getOrDefault("success_days", 0)).intValue() + 1;
        data.put("success_days", successDays);
        goal.setTypeSpecificData(data);

        // 진행률(%) 계산: (총 체크인 수 / 전체 기간 일수) * 100
        long totalDays = ChronoUnit.DAYS.between(goal.getStartDate(), goal.getTargetDate()) + 1;
        BigDecimal progress = BigDecimal.valueOf(successDays)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(totalDays), 2, RoundingMode.HALF_UP);

        goal.setCompletionRate(progress.min(BigDecimal.valueOf(100)));

        switch (goal.getGoalType()) {
            case TYPE_A -> updateTypeAProgress(goal, checkIn);
            case TYPE_B -> updateTypeBProgress(goal, checkIn);
            case TYPE_D -> updateTypeDProgress(goal, checkIn);
        }
    }

    private void updateTypeAProgress(Goal goal, CheckIn checkIn) {
        log.info("수치 목표형(TYPE_A) 진행률 업데이트 완료");
    }

    private void updateTypeBProgress(Goal goal, CheckIn checkIn) {
        log.info("누적 목표형(TYPE_B) 진행률 업데이트 완료");
    }

    private void updateTypeDProgress(Goal goal, CheckIn checkIn) {
        log.info("습관 지속형(TYPE_D) 진행률 업데이트 완료");
    }

    @Transactional(readOnly = true)
    public GoalDayTasksResponse getGoalDayTasks(Long goalId, Long userId, LocalDate date) {
        Goal goal = goalRepository.findById(goalId).orElseThrow(() -> new RuntimeException("목표를 찾을 수 없어요"));
        validateGoalOwner(goal, userId);
        List<DailyCheckinTask> tasks = dailyCheckinTaskRepository.findByGoalIdAndUserIdAndTaskDateOrderByCreatedAtAsc(goalId, userId, date);

        return GoalDayTasksResponse.builder()
                .goalId(goal.getId())
                .goalTitle(goal.getTitle())
                .date(date)
                .totalTaskCount(tasks.size())
                .completedTaskCount((int) tasks.stream().filter(t -> t.getStatus() == ActionTaskStatusType.COMPLETED).count())
                .missedTaskCount((int) tasks.stream().filter(t -> t.getStatus() == ActionTaskStatusType.MISSED).count())
                .pendingTaskCount((int) tasks.stream().filter(t -> t.getStatus() == ActionTaskStatusType.PENDING).count())
                .tasks(tasks.stream().map(GoalDayTaskItemDto::from).toList())
                .build();
    }

    private void validateGoalOwner(Goal goal, Long userId) {
        if (!goal.getUser().getId().equals(userId)) throw new RuntimeException("접근 권한이 없어요");
    }

    private void validateGoalPeriod(LocalDate startDate, LocalDate targetDate) {
        if (startDate == null || targetDate == null) throw new IllegalArgumentException("시작일과 마감일은 필수입니다.");
        if (startDate.isAfter(targetDate)) throw new IllegalArgumentException("시작일은 마감일보다 늦을 수 없습니다.");
    }

    private Integer extractCurrentStreak(Goal goal) {
        Object value = goal.getTypeSpecificData() != null ? goal.getTypeSpecificData().get("current_streak") : null;
        if (value instanceof Number number) return number.intValue();
        try { return value != null ? Integer.parseInt(value.toString()) : 0; } catch (Exception e) { return 0; }
    }

    private String resolveHeatmapLevel(int total, int completed, boolean future) {
        if (future) return "FUTURE";
        if (total <= 0 || completed == 0) return "NONE";
        int rate = (int) Math.round((completed * 100.0) / total);
        if (rate < 50) return "LOW";
        if (rate < 100) return "MID";
        return "HIGH";
    }
}