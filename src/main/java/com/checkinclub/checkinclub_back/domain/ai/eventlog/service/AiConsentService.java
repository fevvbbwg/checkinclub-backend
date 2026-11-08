package com.checkinclub.checkinclub_back.domain.ai.eventlog.service;

import com.checkinclub.checkinclub_back.domain.ai.eventlog.repository.AiEventLogRepository;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import com.checkinclub.checkinclub_back.global.exception.BusinessException;
import com.checkinclub.checkinclub_back.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** AI 학습 동의. 동의한 사용자의 기록만 학습 예시 후보가 된다 */
@Service
@RequiredArgsConstructor
public class AiConsentService {

    private final UserRepository userRepository;
    private final AiEventLogRepository eventLogRepository;

    public record ConsentState(boolean trainingConsent, LocalDateTime consentedAt) {}

    @Transactional(readOnly = true)
    public ConsentState get(Long userId) {
        User user = find(userId);
        return new ConsentState(Boolean.TRUE.equals(user.getAiTrainingConsent()), user.getAiTrainingConsentedAt());
    }

    /** 동의를 거두면 지난 기록도 학습 후보에서 뺀다 */
    @Transactional
    public ConsentState update(Long userId, Boolean consent) {
        if (consent == null) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "동의 여부를 보내 주세요.");
        }
        User user = find(userId);
        boolean before = Boolean.TRUE.equals(user.getAiTrainingConsent());
        if (consent && !before) {
            user.setAiTrainingConsent(true);
            user.setAiTrainingConsentedAt(LocalDateTime.now());
        } else if (!consent && before) {
            user.setAiTrainingConsent(false);
            user.setAiTrainingConsentedAt(null);
            eventLogRepository.revokeTrainingConsent(userId);
        }
        return new ConsentState(Boolean.TRUE.equals(user.getAiTrainingConsent()), user.getAiTrainingConsentedAt());
    }

    private User find(Long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }
}
