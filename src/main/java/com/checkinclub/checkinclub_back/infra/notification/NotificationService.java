package com.checkinclub.checkinclub_back.infra.notification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Service
@Slf4j
public class NotificationService {

    private static final String EXPO_PUSH_URL = "https://exp.host/--/api/v2/push/send";

    private final WebClient webClient = WebClient.builder()
            .baseUrl(EXPO_PUSH_URL)
            .defaultHeader("Accept", "application/json")
            .defaultHeader("Accept-Encoding", "gzip, deflate")
            .build();

    public void send(String pushToken, String title, String body, String url) {
        if (pushToken == null || !pushToken.startsWith("ExponentPushToken")) {
            return;
        }

        Map<String, Object> payload = Map.of(
                "to", pushToken,
                "title", title,
                "body", body,
                "sound", "default",
                "data", Map.of("url", url)
        );

        try {
            webClient.post()
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(payload)
                    .retrieve()
                    .bodyToMono(String.class)
                    .subscribe(
                            response -> log.debug("[Push] 발송 성공: token={}", pushToken),
                            error -> log.warn("[Push] 알림 발송 실패: token={}, error={}", pushToken, error.getMessage())
                    );
        } catch (Exception e) {
            log.warn("[Push] 알림 발송 실패: token={}, error={}", pushToken, e.getMessage());
        }
    }
}
