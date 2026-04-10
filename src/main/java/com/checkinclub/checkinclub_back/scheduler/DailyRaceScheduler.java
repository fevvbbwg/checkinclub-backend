package com.checkinclub.checkinclub_back.scheduler;

import com.checkinclub.checkinclub_back.domain.personal.action.entity.Action;
import com.checkinclub.checkinclub_back.domain.personal.action.repository.ActionRepository;
import com.checkinclub.checkinclub_back.domain.personal.aisupervisor.entity.DelayedRaceTask;
import com.checkinclub.checkinclub_back.domain.personal.aisupervisor.enums.TaskStatus;
import com.checkinclub.checkinclub_back.domain.personal.aisupervisor.enums.TaskType;
import com.checkinclub.checkinclub_back.domain.personal.aisupervisor.repository.DelayedRaceTaskRepository;
import com.checkinclub.checkinclub_back.domain.personal.aisupervisor.service.AIInterventionService;
import com.checkinclub.checkinclub_back.domain.personal.checkin.repository.CheckInRepository;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.checkinclub.checkinclub_back.domain.personal.action.enums.ActionStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static com.checkinclub.checkinclub_back.domain.personal.action.enums.ActionStatus.ACTIVE;

@Component
@RequiredArgsConstructor
@Slf4j
public class DailyRaceScheduler {

    private final UserRepository userRepository;
    private final ActionRepository actionRepository;
    private final CheckInRepository checkInRepository;
    private final DelayedRaceTaskRepository delayedRaceTaskRepository;
    private final AIInterventionService aiInterventionService;

    // 매일 자정 00:00 — 데일리 정산
//    @Scheduled(cron = "0 0 0 * * ?", zone = "Asia/Seoul")
    @Scheduled(cron = "*  1 * * * ?", zone = "Asia/Seoul")
    @Transactional
    public void dailySettlement() {
        log.info("-------------------[자정 정산] 시작 - {}----------------------", LocalDate.now());

        LocalDate yesterday = LocalDate.now().minusDays(1);
        List<User> allUsers = userRepository.findAll();

        int failCount = 0;
        int successCount = 0;
        int recoveryCount = 0;
        int redesignCount = 0;

        for (User user : allUsers) {
            List<Action> activeActions = actionRepository
                    .findByUserIdAndStatus(user.getId(), ActionStatus.ACTIVE);

            if (activeActions.isEmpty()) continue;

            boolean userDidAnyCheckIn = false;

            for (Action action : activeActions) {

                boolean actionCheckedIn = checkInRepository
                        .findByActionIdAndCheckinDate(action.getId(), yesterday)
                        .isPresent();

                if (actionCheckedIn) {
                    action.successAction();
                    actionRepository.save(action);
                    userDidAnyCheckIn = true;
                    successCount++;
                    log.info("------------------액션 성공: {} - {}---------------------", user.getUsername(), action.getTitle());

                } else {
                    action.failAction();
                    actionRepository.save(action);
                    failCount++;

                    log.info("---------------액션 실패: {} - {} (연속실패 {}회)------------",
                            user.getUsername(),
                            action.getTitle(),
                            action.getConsecutiveFailures()
                    );

                    if (action.needsRedesign()) {
                        redesignCount++;
                        log.info("--------------------재설계 대상: {} - {} ({}회 연속 실패)-----------",
                                user.getUsername(),
                                action.getTitle(),
                                action.getConsecutiveFailures()
                        );
                    }
                }
            }

            if (!userDidAnyCheckIn) {
                user.failRace();
                userRepository.save(user);

                if (user.getConsecutiveFailures() >= 3) {
                    scheduleRecoveryMode(user);
                    recoveryCount++;
                }
            }
        }

        log.info("----------------[자정 정산] 완료 — 성공: {}개, 실패: {}개, 재설계대상: {}개, 복귀예약: {}명-------------",
                successCount, failCount, redesignCount, recoveryCount);
    }

 //@Scheduled(cron = "30 * * * * ?", zone = "Asia/Seoul") // 테스트용
@Scheduled(cron = "0 2 0 * * ?", zone = "Asia/Seoul")
public void aiInterventionScan() {
        log.info(" [AI 감독관] 자동 스캔 시작");
        aiInterventionService.scanAndIntervene();
    }

// 매일 08:00 — 모닝 브리핑
@Scheduled(cron = "0 0 8 * * ?", zone = "Asia/Seoul")
@Transactional(readOnly = true)
public void morningBriefing() {
    log.info("----------------------[모닝 브리핑] 시작 - {}-----------------", LocalDate.now());

    List<User> allUsers = userRepository.findAll();

    int briefingCount = 0;
    for (User user : allUsers) {
        List<Action> activeActions = actionRepository
                .findByUserIdAndStatus(user.getId(), ACTIVE);

        if (activeActions.isEmpty()) continue;

        //  실제 푸시 알림으로 교체 예졍
        log.info("----------------모닝 브리핑 → {} | 오늘 액션 {}개 | 🔥 {}일 연속----------------",
                user.getUsername(),
                activeActions.size(),
                user.getCurrentStreak()
        );
        briefingCount++;
    }

    log.info("----------------------- [모닝 브리핑] 완료 — {}명에게 발송-------------------", briefingCount);
}


    // 매일 22:00 — 피트인 경고
    @Scheduled(cron = "0 0 22 * * ?", zone = "Asia/Seoul")
    @Transactional(readOnly = true)
    public void pitStopWarning() {
        log.info("---------------------[피트인 경고] 시작 - {}-------------------", LocalDate.now());

        LocalDate today = LocalDate.now();
        List<User> allUsers = userRepository.findAll();

        int warningCount = 0;
        for (User user : allUsers) {
            List<Action> activeActions = actionRepository
                    .findByUserIdAndStatus(user.getId(), ACTIVE);

            if (activeActions.isEmpty()) continue;

            boolean didCheckIn = !checkInRepository
                    .findByUserIdAndCheckinDate(user.getId(), today)
                    .isEmpty();

            if (!didCheckIn) {
                // 나중에  실제 푸시 알림으로 교체 예정!!!
                log.info("-----------------------피트인 경고 → {} | 마감 2시간 전! 에너지 {}--------------------",
                        user.getUsername(),
                        user.getEnergy()
                );
                warningCount++;
            }
        }

        log.info("--------------------[피트인 경고] 완료 — {}명에게 발송----------------------", warningCount);
    }

    // 매 1분 — 예약된 지연 작업 실행
    @Scheduled(cron = "0 * * * * ?", zone = "Asia/Seoul")
    @Transactional
    public void processDelayedTasks() {
        List<DelayedRaceTask> dueTasks = delayedRaceTaskRepository
                .findByStatusAndScheduledAtBefore(
                        TaskStatus.SCHEDULED,
                        LocalDateTime.now()
                );

        if (dueTasks.isEmpty()) return;

        log.info("----------------------[지연 작업] {}개 실행 시작-----------------------", dueTasks.size());

        for (DelayedRaceTask task : dueTasks) {
            try {
                executeTask(task);
                task.setStatus(TaskStatus.EXECUTED);
                task.setExecutedAt(LocalDateTime.now());
                log.info("----------------------지연 작업 완료: {} → {}----------------------",
                        task.getTaskType(), task.getUser().getUsername());
            } catch (Exception e) {
                task.setRetryCount(task.getRetryCount() + 1);
                task.setLastError(e.getMessage());

                if (!task.canRetry()) {
                    task.setStatus(TaskStatus.FAILED);
                    log.error("---------------지연 작업 최종 실패: {} → {}-----------------",
                            task.getTaskType(), task.getUser().getUsername());
                } else {
                    task.setScheduledAt(LocalDateTime.now().plusMinutes(5));
                    log.warn("-------------------지연 작업 재시도 예약: {} ({}/{}회)-------------------",
                            task.getTaskType(),
                            task.getRetryCount(),
                            task.getMaxRetries());
                }
            }
            delayedRaceTaskRepository.save(task);
        }
    }

    // 복귀 모드 예약 (5일 잠수 → 3일 후 실행)
    private void scheduleRecoveryMode(User user) {

        boolean alreadyScheduled = delayedRaceTaskRepository
                .existsByUserIdAndTaskTypeAndStatus(
                        user.getId(),
                        TaskType.RECOVERY_MODE,
                        TaskStatus.SCHEDULED
                );

        if (alreadyScheduled) return;

        DelayedRaceTask task = DelayedRaceTask.builder()
                .user(user)
                .taskType(TaskType.RECOVERY_MODE)
                .scheduledAt(LocalDateTime.now().plusDays(3))
                .build();

        delayedRaceTaskRepository.save(task);
        log.info("-----------------복귀 모드 예약: {} → 3일 후 실행-----------------", user.getUsername());
    }


    private void executeTask(DelayedRaceTask task) {
        switch (task.getTaskType()) {
            case RECOVERY_MODE -> executeRecoveryMode(task);
            case APPROVAL_REMINDER -> executeApprovalReminder(task);
        }
    }


    private void executeRecoveryMode(DelayedRaceTask task) {
        User user = task.getUser();
        user.setRecoveryMode(true);
        userRepository.save(user);

        // 나중에  푸시 알림 추가 예정ㅇ
        log.info("----------------복귀 모드 활성화: {} | 차고에 먼지가 쌓였어요 헝헝...----------------",
                user.getUsername());
    }

    // AI 추천 승인 리마인더
    private void executeApprovalReminder(DelayedRaceTask task) {
        log.info("-------------승인 리마인더: {}--------------", task.getUser().getUsername());
    }






}
