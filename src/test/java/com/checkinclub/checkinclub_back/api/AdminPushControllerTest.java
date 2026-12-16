package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.adminconsole.entity.AdminConsoleRecord;
import com.checkinclub.checkinclub_back.domain.adminconsole.repository.AdminConsoleRecordRepository;
import com.checkinclub.checkinclub_back.domain.adminconsole.service.AdminRecordRealtimeService;
import com.checkinclub.checkinclub_back.domain.personal.notification.enums.NotificationType;
import com.checkinclub.checkinclub_back.domain.personal.notification.service.NotificationCommandService;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminPushControllerTest {
    @Mock UserRepository users;
    @Mock NotificationCommandService notifications;
    @Mock AdminConsoleRecordRepository records;
    @Mock AdminRecordRealtimeService realtime;
    @InjectMocks AdminPushController controller;

    @AfterEach void clearSecurityContext() { SecurityContextHolder.clearContext(); }

    @Test void sendsOnlyToActiveTokenRecipientsAndRecordsPushAndAuditWithoutCallingExpoDirectly() {
        User recipient = User.builder().id(12L).username("test-recipient").email("test@example.local")
                .nickname("Test Recipient").role("ROLE_USER").status("ACTIVE").pushToken("ExponentPushToken[test]").build();
        when(users.findAllByStatusAndPushTokenStartingWith("ACTIVE", "ExponentPushToken")).thenReturn(List.of(recipient));
        when(records.save(any(AdminConsoleRecord.class))).thenAnswer(call -> call.getArgument(0));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("codex-test-admin", "", List.of()));

        var response = controller.send(new AdminPushController.PushInput("  Test title  ", "  Test body  ", "  /feed  "));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(notifications).notify(recipient, NotificationType.SYSTEM, "Test title", "Test body", "/feed");
        ArgumentCaptor<AdminConsoleRecord> saved = ArgumentCaptor.forClass(AdminConsoleRecord.class);
        verify(records, times(2)).save(saved.capture());
        assertEquals("PUSH", saved.getAllValues().get(0).getRecordType());
        assertEquals("REQUESTED", saved.getAllValues().get(0).getStatus());
        assertEquals("scope=ALL, recipients=1", saved.getAllValues().get(0).getMetadata());
        assertEquals("ADMIN_AUDIT", saved.getAllValues().get(1).getRecordType());
        verify(realtime).publishAfterCommit("PUSH", null);
        verify(realtime).publishAfterCommit("ADMIN_AUDIT", null);
        verify(realtime).publishAfterCommit("USER_ACTIVITY", null);
    }

    @Test void rejectsBlankPushBeforeLookingUpRecipientsOrSending() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.send(new AdminPushController.PushInput(" ", "body", "")));
        verifyNoInteractions(users, notifications, records, realtime);
    }
}
