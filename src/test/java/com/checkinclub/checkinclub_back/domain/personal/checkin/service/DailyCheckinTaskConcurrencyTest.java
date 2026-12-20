package com.checkinclub.checkinclub_back.domain.personal.checkin.service;

import com.checkinclub.checkinclub_back.domain.personal.action.entity.Action;
import com.checkinclub.checkinclub_back.domain.personal.action.enums.ActionStatus;
import com.checkinclub.checkinclub_back.domain.personal.action.repository.ActionRepository;
import com.checkinclub.checkinclub_back.domain.personal.checkin.repository.DailyCheckinTaskRepository;
import com.checkinclub.checkinclub_back.domain.personal.goal.entity.Goal;
import com.checkinclub.checkinclub_back.domain.personal.goal.enums.GoalStatus;
import com.checkinclub.checkinclub_back.domain.personal.goal.enums.GoalType;
import com.checkinclub.checkinclub_back.domain.personal.goal.repository.GoalRepository;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:task_concurrency;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa",
        "spring.datasource.password=", "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.sql.init.mode=never", "spring.jpa.show-sql=false"})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(DailyCheckinTaskService.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class DailyCheckinTaskConcurrencyTest {
    @Autowired UserRepository users;
    @Autowired GoalRepository goals;
    @Autowired ActionRepository actions;
    @Autowired DailyCheckinTaskRepository tasks;
    @Autowired DailyCheckinTaskService service;

    @Test
    void simultaneousRequestsCreateOneTask() throws Exception {
        String id = UUID.randomUUID().toString();
        User user = users.saveAndFlush(User.builder().username(id).email(id + "@example.test")
                .passwordHash("test").nickname("test").role("USER").status("ACTIVE").build());
        LocalDate date = LocalDate.of(2026, 12, 20);
        Goal goal = goals.saveAndFlush(Goal.builder().user(user).title("test").goalType(GoalType.TYPE_D)
                .status(GoalStatus.GOAL_ACTIVE).startDate(date).targetDate(date.plusDays(7)).build());
        Action action = actions.saveAndFlush(Action.builder().user(user).goal(goal).title("test")
                .status(ActionStatus.ACTIVE).build());
        CountDownLatch start = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> { start.await(); return service.createTasksForUserByDate(user.getId(), date); });
            var second = executor.submit(() -> { start.await(); return service.createTasksForUserByDate(user.getId(), date); });
            start.countDown();
            assertThat(first.get(15, TimeUnit.SECONDS) + second.get(15, TimeUnit.SECONDS)).isEqualTo(1);
        }
        assertThat(tasks.findAllByActionIdAndUserIdAndTaskDate(action.getId(), user.getId(), date)).hasSize(1);
    }
}
