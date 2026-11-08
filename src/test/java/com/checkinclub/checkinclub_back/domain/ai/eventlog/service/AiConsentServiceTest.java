package com.checkinclub.checkinclub_back.domain.ai.eventlog.service;

import com.checkinclub.checkinclub_back.domain.ai.eventlog.repository.AiEventLogRepository;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import com.checkinclub.checkinclub_back.global.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AiConsentServiceTest {

    @Mock UserRepository users;
    @Mock AiEventLogRepository events;
    @InjectMocks AiConsentService service;

    @Test
    void 동의하면_시각을_남긴다() {
        User user = new User();
        user.setAiTrainingConsent(false);
        when(users.findById(1L)).thenReturn(Optional.of(user));

        AiConsentService.ConsentState state = service.update(1L, true);

        assertThat(state.trainingConsent()).isTrue();
        assertThat(state.consentedAt()).isNotNull();
        verifyNoInteractions(events);
    }

    @Test
    void 동의를_거두면_지난_기록도_학습_후보에서_뺀다() {
        User user = new User();
        user.setAiTrainingConsent(true);
        when(users.findById(1L)).thenReturn(Optional.of(user));

        AiConsentService.ConsentState state = service.update(1L, false);

        assertThat(state.trainingConsent()).isFalse();
        assertThat(state.consentedAt()).isNull();
        verify(events).revokeTrainingConsent(1L);
    }

    @Test
    void 동의_여부가_없으면_거절한다() {
        assertThatThrownBy(() -> service.update(1L, null)).isInstanceOf(BusinessException.class);
    }
}
