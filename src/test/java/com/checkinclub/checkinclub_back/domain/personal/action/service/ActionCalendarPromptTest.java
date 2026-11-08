package com.checkinclub.checkinclub_back.domain.personal.action.service;

import com.checkinclub.checkinclub_back.domain.personal.action.entity.Action;
import com.checkinclub.checkinclub_back.domain.personal.action.repository.ActionRepository;
import com.checkinclub.checkinclub_back.domain.personal.checkin.repository.CheckInRepository;
import com.checkinclub.checkinclub_back.domain.personal.checkin.repository.DailyCheckinTaskRepository;
import com.checkinclub.checkinclub_back.domain.personal.calendar.service.CalendarScheduleService;
import com.checkinclub.checkinclub_back.domain.personal.notification.service.NotificationCommandService;
import com.checkinclub.checkinclub_back.domain.personal.userContext.service.UserContextService;
import com.checkinclub.checkinclub_back.domain.personal.goal.entity.Goal;
import com.checkinclub.checkinclub_back.domain.personal.goal.enums.GoalType;
import com.checkinclub.checkinclub_back.domain.personal.goal.repository.GoalRepository;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.infra.ollama.OllamaAIService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActionCalendarPromptTest {
    @Mock ActionRepository actions;
    @Mock GoalRepository goals;
    @Mock CheckInRepository checkins;
    @Mock DailyCheckinTaskRepository dailyTasks;
    @Mock OllamaAIService ai;
    @Mock NotificationCommandService notifications;
    @Mock UserContextService context;
    @Mock CalendarScheduleService calendar;
    ActionService service;

    @BeforeEach void setup() {
        service = new ActionService(actions, goals, checkins, dailyTasks, new ObjectMapper(), ai, notifications, context, calendar);
        Goal goal = Goal.builder().id(1L).user(User.builder().id(2L).nickname("test").build())
                .title("Read").goalType(GoalType.TYPE_D).startDate(LocalDate.now())
                .targetDate(LocalDate.now().plusDays(7)).build();
        when(goals.findById(1L)).thenReturn(Optional.of(goal));
        when(context.getPromptSummary(2L)).thenReturn("calendar-date-availability");
        when(actions.save(any(Action.class))).thenAnswer(invocation -> {
            Action action = invocation.getArgument(0);
            action.setId(10L);
            return action;
        });
    }

    @Test void regularGenerationReceivesCalendarAndQueuesAfterConfirmation() {
        when(ai.generateActions(anyString(), anyString(), anyString(), anyString()))
                .thenReturn("{\"actions\":[{\"title\":\"Read\",\"kind\":\"MEASUREMENT\"}]}");
        service.generateActions(1L, false);
        verify(ai).generateActions(eq("Read"), eq("TYPE_D"), anyString(), contains("calendar-date-availability"));
        verify(calendar).captureSuggestions(any(), any());
        verify(calendar).confirmGoal(1L);
    }

    @Test void candidatesReceiveCalendarButAreNotQueuedForExport() {
        when(ai.generateMultipleActionSets(anyString(), anyString(), anyString(), anyString()))
                .thenReturn("{\"candidateSets\":[{\"setIndex\":1,\"actions\":[{\"title\":\"Read\"}]}]}");
        service.generateCandidates(1L, "survey");
        verify(ai).generateMultipleActionSets(eq("Read"), eq("TYPE_D"), anyString(), contains("calendar-date-availability"));
        verify(calendar).captureSuggestions(any(), any());
        verify(calendar, never()).confirmGoal(anyLong());
    }
}
