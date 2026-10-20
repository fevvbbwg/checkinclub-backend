package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.adminconsole.entity.AdminConsoleRecord;
import com.checkinclub.checkinclub_back.domain.adminconsole.repository.AdminConsoleRecordRepository;
import com.checkinclub.checkinclub_back.domain.adminconsole.service.AdminRecordRealtimeService;
import com.checkinclub.checkinclub_back.domain.personal.notification.enums.NotificationType;
import com.checkinclub.checkinclub_back.domain.personal.notification.service.NotificationCommandService;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/push")
@RequiredArgsConstructor
public class AdminPushController {
    private final UserRepository users;
    private final NotificationCommandService notifications;
    private final AdminConsoleRecordRepository records;
    private final AdminRecordRealtimeService realtime;

    @PostMapping("/send")
    @Transactional
    public ResponseEntity<ApiResponse<Map<String, Integer>>> send(@RequestBody PushInput input) {
        if (input.title() == null || input.title().isBlank() || input.title().length() > 100 || input.body() == null || input.body().isBlank() || input.body().length() > 500) {
            throw new IllegalArgumentException("제목과 본문을 입력하세요. (제목 100자, 본문 500자 이내)");
        }
        var recipients = users.findAllByStatusAndPushTokenIsNotNull("ACTIVE");
        recipients.forEach(user -> notifications.notify(user, NotificationType.SYSTEM, input.title().trim(), input.body().trim(), input.deepLink() == null ? "" : input.deepLink().trim()));
        AdminConsoleRecord log = new AdminConsoleRecord();
        log.setRecordType("PUSH"); log.setTitle(input.title().trim()); log.setContent(input.body().trim());
        log.setStatus("SENT"); log.setActorName(org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName());
        log.setMetadata("recipients=" + recipients.size()); records.save(log); realtime.publishAfterCommit("PUSH", log.getId());
        AdminConsoleRecord audit = new AdminConsoleRecord(); audit.setRecordType("ADMIN_AUDIT"); audit.setTitle("푸시 발송 · " + input.title().trim());
        audit.setContent("수신 대상 " + recipients.size() + "명"); audit.setStatus("RECORDED"); audit.setActorName(log.getActorName()); audit.setRelatedId(log.getId()); records.save(audit); realtime.publishAfterCommit("ADMIN_AUDIT", audit.getId()); realtime.publishAfterCommit("USER_ACTIVITY", null);
        return ResponseEntity.ok(ApiResponse.success(Map.of("recipientCount", recipients.size()), "푸시 알림 요청을 처리했습니다."));
    }

    public record PushInput(String title, String body, String deepLink) {}
}
