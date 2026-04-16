package com.checkinclub.checkinclub_back.domain.personal.activityLog.service;

import com.checkinclub.checkinclub_back.domain.personal.activityLog.entity.UserActivityLog;
import com.checkinclub.checkinclub_back.domain.personal.activityLog.enums.ActivityType;
import com.checkinclub.checkinclub_back.domain.personal.activityLog.repository.UserActivityLogRepository;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ActivityLogService {

    private final UserActivityLogRepository activityLogRepository;

    /**
     * 사용자의 특정 활동과 연관 데이터를 로깅합니다.
     * 
     * @param user         활동 주체 User
     * @param type         활동 타입 Enum
     * @param activityData 활동 데이터 (JSONB 형태로 저장될 Map)
     * @return 저장된 ActivityLog 엔티티
     */
    @Transactional
    public UserActivityLog logActivity(User user, ActivityType type, Map<String, Object> activityData) {
        if (user == null || type == null) {
            log.warn("[ActivityLogService] 유저 또는 활동 타입이 누락되어 로깅을 스킵합니다.");
            return null;
        }

        UserActivityLog logEntry = UserActivityLog.builder()
                .user(user)
                .activityType(type)
                .activityData(activityData != null ? activityData : Map.of())
                .build();

        log.info("[ActivityLogService] 활동 로그 저장: User={}, Type={}", user.getId(), type);
        return activityLogRepository.save(logEntry);
    }
}
