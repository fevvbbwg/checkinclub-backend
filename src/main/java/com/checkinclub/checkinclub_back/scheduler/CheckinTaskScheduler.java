package com.checkinclub.checkinclub_back.scheduler;

import com.checkinclub.checkinclub_back.domain.personal.checkin.service.DailyCheckinTaskService;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class CheckinTaskScheduler {

    private final DailyCheckinTaskService dailyCheckinTaskService;
    private final UserRepository userRepository;

    @Scheduled(cron = "0 0 0 * * *", zone = "Asia/Seoul")
    public void createTodayTasks() {
        List<User> users = userRepository.findAll();

        for (User user : users) {
            try {
                dailyCheckinTaskService.createTodayTasksForUser(user.getId());
            } catch (Exception e) {
                log.warn("오늘 task 생성 실패 userId={}: {}", user.getId(), e.getMessage());
            }
        }
    }

    @Scheduled(cron = "0 5 0 * * *", zone = "Asia/Seoul")
    public void markYesterdayMissed() {
        try {
            dailyCheckinTaskService.markMissedTasksOfYesterday();
        } catch (Exception e) {
            log.warn("미완료 task missed 처리 실패: {}", e.getMessage());
        }
    }
}