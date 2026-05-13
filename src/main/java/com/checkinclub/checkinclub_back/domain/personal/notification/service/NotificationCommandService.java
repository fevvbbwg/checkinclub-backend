package com.checkinclub.checkinclub_back.domain.personal.notification.service;

import com.checkinclub.checkinclub_back.domain.personal.notification.entity.Notification;
import com.checkinclub.checkinclub_back.domain.personal.notification.enums.NotificationType;
import com.checkinclub.checkinclub_back.domain.personal.notification.repository.NotificationRepository;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.checkinclub.checkinclub_back.infra.notification.NotificationService;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class NotificationCommandService {

    private final NotificationRepository notificationRepository;
    private final NotificationService pushSender;

    public void notify(User recipient, NotificationType type, String title, String body, String deepLink) {
        if (recipient == null) {
            return;
        }

        notificationRepository.save(
                Notification.builder()
                        .user(recipient)
                        .type(type)
                        .title(title)
                        .body(body)
                        .deepLink(deepLink)
                        .build()
        );

        if (recipient.getPushToken() != null) {
            pushSender.send(recipient.getPushToken(), title, body, deepLink == null ? "" : deepLink);
        }
    }
}
