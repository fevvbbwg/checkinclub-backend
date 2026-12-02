package com.checkinclub.checkinclub_back.scheduler;

import com.checkinclub.checkinclub_back.domain.personal.checkin.entity.DailyCheckinTask;
import com.checkinclub.checkinclub_back.domain.personal.checkin.repository.DailyCheckinTaskRepository;
import com.checkinclub.checkinclub_back.domain.personal.notification.enums.NotificationType;
import com.checkinclub.checkinclub_back.domain.personal.notification.service.NotificationCommandService;
import com.checkinclub.checkinclub_back.domain.personal.report.entity.PersonalReport;
import com.checkinclub.checkinclub_back.domain.personal.report.entity.ReportContent;
import com.checkinclub.checkinclub_back.domain.personal.report.service.PersonalReportService;
import com.checkinclub.checkinclub_back.domain.personal.report.service.ReportNudge;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;

/**
 * 리포트 분석을 알림으로 잇는다.
 * - 매시 정각(07–21시): 리포트가 찾은 '가장 잘 되는 시간대'에 남은 체크인을 알린다
 * - 목 20:00: 지난주 리포트와 이번 주 지금까지를 비교한 중간 점검
 * 문장은 리포트에 AI 가 이미 써 둔 것(처방 · 미션 · 요일)으로 만든다. 알림마다 AI 를 부르지 않는다.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ReportNudgeScheduler {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");

    private final UserRepository userRepository;
    private final DailyCheckinTaskRepository dailyCheckinTaskRepository;
    private final NotificationCommandService notificationCommandService;
    private final PersonalReportService reportService;

    @Scheduled(cron = "0 0 7-21 * * *", zone = "Asia/Seoul")
    public void prescriptionReminder() {
        LocalDateTime now = LocalDateTime.now(KST);
        LocalDate today = now.toLocalDate();
        int hour = now.getHour();
        int sent = 0;

        for (User user : userRepository.findAll()) {
            try {
                Optional<PersonalReport> report = reportService.latestCompletedWeekly(user.getId());
                if (report.isEmpty()) {
                    continue;
                }
                ReportContent content = report.get().getContent();
                if (ReportNudge.reminderHour(content).filter(h -> h == hour).isEmpty()) {
                    continue;
                }

                List<DailyCheckinTask> tasks =
                        dailyCheckinTaskRepository.findByUserIdAndTaskDateOrderByCreatedAtAsc(user.getId(), today);
                int left = (int) tasks.stream().filter(t -> !t.isCompleted()).count();
                if (left == 0) {
                    continue;
                }

                ReportNudge.Message msg = ReportNudge.prescription(content, today.getDayOfWeek(), left);
                if (notificationCommandService.remindCheckin(user, msg.title(), msg.body())) {
                    sent++;
                }
            } catch (Exception e) {
                log.warn("[알림] 처방 시간대 알림 실패 userId={}: {}", user.getId(), e.getMessage());
            }
        }
        if (sent > 0) log.info("[알림] {}시 처방 시간대 알림 {}명", hour, sent);
    }

    @Scheduled(cron = "0 0 20 * * THU", zone = "Asia/Seoul")
    public void midweekCheckup() {
        LocalDate today = LocalDate.now(KST);
        LocalDate monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        int daysLeft = DayOfWeek.SUNDAY.getValue() - today.getDayOfWeek().getValue();
        int sent = 0;

        for (User user : userRepository.findAll()) {
            try {
                Optional<PersonalReport> last = reportService.lastWeekReport(user.getId());
                if (last.isEmpty()) {
                    continue;
                }
                List<DailyCheckinTask> tasks =
                        dailyCheckinTaskRepository.findByUserIdAndTaskDateBetween(user.getId(), monday, today);
                if (tasks.isEmpty()) {
                    continue;
                }
                int done = (int) tasks.stream().filter(DailyCheckinTask::isCompleted).count();

                ReportNudge.Message msg = ReportNudge.midweek(last.get(), done, tasks.size(), daysLeft);
                notificationCommandService.notify(
                        user,
                        NotificationType.AI_REPORT,
                        msg.title(),
                        msg.body(),
                        "/report/" + last.get().getId()
                );
                sent++;
            } catch (Exception e) {
                log.warn("[알림] 중간 점검 알림 실패 userId={}: {}", user.getId(), e.getMessage());
            }
        }
        log.info("[알림] 주중 점검 알림 {}명", sent);
    }
}
