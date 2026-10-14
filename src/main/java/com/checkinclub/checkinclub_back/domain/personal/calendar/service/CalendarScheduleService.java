package com.checkinclub.checkinclub_back.domain.personal.calendar.service;

import com.checkinclub.checkinclub_back.domain.personal.action.entity.Action;
import com.checkinclub.checkinclub_back.domain.personal.action.enums.ActionStatus;
import com.checkinclub.checkinclub_back.domain.personal.action.repository.ActionRepository;
import com.checkinclub.checkinclub_back.domain.personal.calendar.dto.CalendarScheduleResponse;
import com.checkinclub.checkinclub_back.domain.personal.calendar.entity.CalendarSchedule;
import com.checkinclub.checkinclub_back.domain.personal.calendar.enums.*;
import com.checkinclub.checkinclub_back.domain.personal.calendar.repository.CalendarScheduleRepository;
import com.checkinclub.checkinclub_back.domain.personal.goal.entity.Goal;
import com.checkinclub.checkinclub_back.domain.personal.goal.enums.GoalStatus;
import com.checkinclub.checkinclub_back.domain.personal.goal.repository.GoalRepository;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class CalendarScheduleService {
    private final CalendarScheduleRepository scheduleRepository;
    private final GoalRepository goalRepository;
    private final CalendarPersistenceService persistenceService;
    private final ActionRepository actionRepository;

    public void requireOwner(Long goalId, Long userId) {
        if (!goalRepository.findById(goalId).orElseThrow(() -> error("목표를 찾을 수 없습니다."))
                .getUser().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인 목표만 변경할 수 있습니다.");
        }
    }

    public void captureSuggestions(Action action, JsonNode node) {
        Optional<CalendarCredentials> credentials = persistenceService.readCredentials(action.getUser().getId());
        JsonNode suggestions = node.path("calendarSchedule");
        if (!suggestions.isArray() || suggestions.isEmpty()) {
            if (credentials.map(CalendarCredentials::autoRegisterEnabled).orElse(false)) {
                throw error("AI가 실행 시간을 생성하지 못했습니다. 빈 시간을 확인하고 다시 설계해주세요.");
            }
            return;
        }
        if (suggestions.size() > 42) throw error("행동별 일정은 최대 42개입니다.");
        List<CalendarSchedule> pending = new ArrayList<>();
        for (JsonNode suggestion : suggestions) {
            Instant start;
            Instant end;
            try {
                start = OffsetDateTime.parse(suggestion.path("startsAt").asText()).toInstant();
                end = OffsetDateTime.parse(suggestion.path("endsAt").asText()).toInstant();
            } catch (DateTimeException e) { throw error("AI 일정의 시작·종료 시각 형식이 올바르지 않습니다."); }
            validatePeriod(start, end, action.getGoal());
            if (pending.stream().anyMatch(s -> overlaps(start, end, s.getStartsAt(), s.getEndsAt()))) {
                throw error("동일 행동의 실행 시간이 겹칩니다.");
            }
            pending.add(CalendarSchedule.builder().action(action).startsAt(start).endsAt(end)
                    .accountVersion(credentials.map(CalendarCredentials::accountVersion).orElse(null)).build());
        }
        scheduleRepository.saveAll(pending);
    }

    public void discardCandidateSchedules(Long goalId) {
        List<CalendarSchedule> candidates = scheduleRepository.findByActionGoalIdOrderByStartsAtAsc(goalId).stream()
                .filter(s -> s.getAction().getStatus() == ActionStatus.CANDIDATE).toList();
        scheduleRepository.deleteAll(candidates);
        scheduleRepository.flush();
    }

    public void confirmGoal(Long goalId) {
        Goal goal = goalRepository.findById(goalId).orElseThrow(() -> error("목표를 찾을 수 없습니다."));
        List<CalendarSchedule> schedules = scheduleRepository.findByActionGoalIdOrderByStartsAtAsc(goalId);
        CalendarCredentials ownerConnection = persistenceService.readCredentials(goal.getUser().getId()).orElse(null);
        if (ownerConnection != null && ownerConnection.autoRegisterEnabled() && goal.getStatus() == GoalStatus.GOAL_ACTIVE) {
            for (Action action : actionRepository.findByGoalIdAndStatus(goalId, ActionStatus.ACTIVE)) {
                if (schedules.stream().noneMatch(s -> s.getAction().getId().equals(action.getId())
                        && s.getStartsAt().isAfter(Instant.now()))) {
                    throw error("실행 시간이 없는 행동이 있습니다. AI 코스를 다시 설계해주세요.");
                }
            }
        }
        for (CalendarSchedule schedule : schedules) {
            if (schedule.getAction().getStatus() == ActionStatus.CANDIDATE) continue;
            if (schedule.getAction().getStatus() != ActionStatus.ACTIVE) {
                if (schedule.getStatus() != CalendarScheduleStatus.CANCELLED) schedule.cancel();
                continue;
            }
            CalendarCredentials credentials = persistenceService.readCredentials(schedule.getAction().getUser().getId())
                    .orElse(null);
            if (credentials != null && credentials.autoRegisterEnabled() && credentials.writeGranted()
                    && credentials.status() != CalendarConnectionStatus.REVOKED
                    && goal.getStatus() == GoalStatus.GOAL_ACTIVE
                    && (schedule.getStatus() == CalendarScheduleStatus.DRAFT || !schedule.isDesiredPresent())) {
                List<CalendarSchedule> overlaps = scheduleRepository.findOverlappingActive(credentials.userId(),
                        schedule.getStartsAt(), schedule.getEndsAt());
                if (overlaps.stream().anyMatch(s -> !s.getId().equals(schedule.getId()))) {
                    throw error("확정한 행동 일정이 다른 행동 일정과 겹칩니다.");
                }
                schedule.queue(credentials.accountVersion());
            }
        }
    }

    public void cancelGoal(Long goalId) {
        scheduleRepository.findByActionGoalIdOrderByStartsAtAsc(goalId).forEach(CalendarSchedule::cancel);
    }

    public void refreshAction(Long actionId) {
        scheduleRepository.findByActionId(actionId).stream()
                .filter(s -> s.isDesiredPresent() && s.getCalendarId() != null)
                .forEach(s -> s.queue(s.getAccountVersion()));
    }

    public List<CalendarScheduleResponse> list(Long goalId, Long userId) {
        requireOwner(goalId, userId);
        return scheduleRepository.findByActionGoalIdOrderByStartsAtAsc(goalId).stream()
                .map(CalendarScheduleResponse::from).toList();
    }

    public void retry(Long goalId, Long userId) {
        requireOwner(goalId, userId);
        CalendarCredentials credentials = persistenceService.readCredentials(userId)
                .orElseThrow(() -> error("Google 캘린더를 연결해주세요."));
        if (!credentials.autoRegisterEnabled() || !credentials.writeGranted()
                || credentials.status() == CalendarConnectionStatus.REVOKED) throw error("자동 등록 권한을 확인해주세요.");
        scheduleRepository.findByActionGoalIdOrderByStartsAtAsc(goalId).stream()
                .filter(s -> !s.isDesiredPresent() || (s.getAction().getStatus() == ActionStatus.ACTIVE
                        && s.getStartsAt().isAfter(Instant.now())))
                .filter(s -> s.getStatus() == CalendarScheduleStatus.FAILED || s.getStatus() == CalendarScheduleStatus.DRAFT)
                .filter(s -> s.getAccountVersion() == null || s.getAccountVersion().equals(credentials.accountVersion()))
                .forEach(s -> s.retry(credentials.accountVersion()));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean hasInternalConflict(ExportJob job) {
        return scheduleRepository.findOverlappingActive(job.userId(), job.start(), job.end()).stream()
                .anyMatch(s -> !s.getId().equals(job.id()));
    }

    public void rejectAutomaticFallback(Long userId) {
        if (persistenceService.readCredentials(userId).map(CalendarCredentials::autoRegisterEnabled).orElse(false)) {
            throw error("AI 일정 응답이 올바르지 않습니다. 오류 내용을 확인하고 코스를 다시 설계해주세요.");
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public List<Long> readyIds() { return scheduleRepository.findReadyIds(Instant.now(), PageRequest.of(0, 50)); }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Optional<ExportJob> claim(Long id) {
        CalendarSchedule schedule = scheduleRepository.findForUpdate(id).orElse(null);
        if (schedule == null || schedule.getStatus() == CalendarScheduleStatus.CANCELLED
                || schedule.getStatus() == CalendarScheduleStatus.DRAFT || schedule.getStatus() == CalendarScheduleStatus.SYNCED
                || (schedule.getLeaseUntil() != null && schedule.getLeaseUntil().isAfter(Instant.now()))
                || (schedule.getNextAttemptAt() != null && schedule.getNextAttemptAt().isAfter(Instant.now()))) return Optional.empty();
        Goal goal = schedule.getAction().getGoal();
        if (schedule.isDesiredPresent() && (schedule.getAction().getStatus() != ActionStatus.ACTIVE
                || goal.getStatus() != GoalStatus.GOAL_ACTIVE)) schedule.cancel();
        if (schedule.isDesiredPresent() && !schedule.getStartsAt().isAfter(Instant.now())) {
            schedule.abandon("실행 시작 시각이 지났습니다.");
            return Optional.empty();
        }
        schedule.claim();
        return Optional.of(new ExportJob(schedule.getId(), schedule.getAction().getUser().getId(),
                schedule.getAccountVersion(), schedule.getCalendarId(), schedule.getEventId(),
                schedule.getAction().getTitle(), schedule.getStartsAt(), schedule.getEndsAt(),
                schedule.isDesiredPresent(), schedule.getRevision(), schedule.getLeaseToken()));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void bindCalendar(ExportJob job, String calendarId) {
        scheduleRepository.findForUpdate(job.id()).filter(s -> job.leaseToken().equals(s.getLeaseToken()))
                .ifPresent(s -> s.bindCalendar(calendarId));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void complete(ExportJob job, String calendarId, String failure, boolean abandon) {
        scheduleRepository.findForUpdate(job.id()).filter(s -> job.leaseToken().equals(s.getLeaseToken())).ifPresent(s -> {
            if (abandon && s.getRevision() == job.revision()) s.abandon(failure);
            else if (failure == null) s.succeeded(job.revision(), calendarId);
            else s.failed(job.revision(), failure);
        });
    }

    public static void validatePeriod(Instant start, Instant end, Goal goal) {
        ZonedDateTime localStart = start.atZone(CalendarSummarizer.SEOUL);
        ZonedDateTime localEnd = end.atZone(CalendarSummarizer.SEOUL);
        LocalDate today = LocalDate.now(CalendarSummarizer.SEOUL);
        if (!end.isAfter(start) || !start.isAfter(Instant.now())
                || !localStart.toLocalDate().equals(localEnd.toLocalDate())
                || localStart.toLocalTime().isBefore(LocalTime.of(7, 0))
                || localEnd.toLocalTime().isAfter(LocalTime.of(23, 0))
                || localStart.toLocalDate().isBefore(goal.getStartDate())
                || localEnd.toLocalDate().isAfter(goal.getTargetDate())
                || !localStart.toLocalDate().isBefore(today.plusDays(CalendarSummarizer.RANGE_DAYS))) {
            throw error("일정은 목표 기간과 향후 14일의 07:00~23:00 안에 배치해야 합니다.");
        }
    }
    private static boolean overlaps(Instant start, Instant end, Instant otherStart, Instant otherEnd) {
        return start.isBefore(otherEnd) && end.isAfter(otherStart);
    }
    private static ResponseStatusException error(String message) {
        return new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, message);
    }
    public record ExportJob(Long id, Long userId, String accountVersion, String calendarId,
            String eventId, String title, Instant start, Instant end, boolean desiredPresent,
            int revision, String leaseToken) {}
}
