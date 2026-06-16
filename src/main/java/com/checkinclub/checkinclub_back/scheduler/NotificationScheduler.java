package com.checkinclub.checkinclub_back.scheduler;

import com.checkinclub.checkinclub_back.domain.personal.checkin.entity.DailyCheckinTask;
import com.checkinclub.checkinclub_back.domain.personal.checkin.repository.DailyCheckinTaskRepository;
import com.checkinclub.checkinclub_back.domain.personal.notification.enums.NotificationType;
import com.checkinclub.checkinclub_back.domain.personal.notification.service.NotificationCommandService;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationScheduler {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");

    private final UserRepository userRepository;
    private final DailyCheckinTaskRepository dailyCheckinTaskRepository;
    private final NotificationCommandService notificationCommandService;

    @Scheduled(cron = "0 0 12 * * *", zone = "Asia/Seoul")
    public void sendDailyCheckinStatus() {
        LocalDate today = LocalDate.now(KST);
        List<User> users = userRepository.findAll();

        for (User user : users) {
            try {
                List<DailyCheckinTask> tasks =
                        dailyCheckinTaskRepository.findByUserIdAndTaskDateOrderByCreatedAtAsc(user.getId(), today);
                if (tasks.isEmpty()) {
                    continue;
                }

                long total = tasks.size();
                long done = tasks.stream().filter(DailyCheckinTask::isCompleted).count();
                if (done >= total) {
                    continue;
                }

                long left = total - done;
                String body = String.format("오늘 %d/%d 완료! 남은 %d개를 마저 인증해볼까요?", done, total, left);
                notificationCommandService.notify(
                        user,
                        NotificationType.CHECKIN_STATUS,
                        "오늘의 체크인 현황 🏁",
                        body,
                        "/main/MainScreen"
                );
            } catch (Exception e) {
                log.warn("[알림] 체크인 현황 알림 실패 userId={}: {}", user.getId(), e.getMessage());
            }
        }
    }

    @Scheduled(cron = "0 0 9 * * MON", zone = "Asia/Seoul")
    public void sendWeeklyAiReport() {
        List<User> users = userRepository.findAll();

        for (User user : users) {
            try {
                Integer streakBox = user.getCurrentStreak();
                int streak = streakBox == null ? 0 : streakBox;
                String body = String.format(
                        "이번 주 활동 리포트가 준비됐어요! 현재 연속 %d일 — 홈에서 AI 분석을 확인해보세요.", streak);
                notificationCommandService.notify(
                        user,
                        NotificationType.AI_REPORT,
                        "이번 주 AI 분석 리포트 도착",
                        body,
                        "/main/MainScreen"
                );
            } catch (Exception e) {
                log.warn("[알림] AI 리포트 알림 실패 userId={}: {}", user.getId(), e.getMessage());
            }
        }
    }
}
