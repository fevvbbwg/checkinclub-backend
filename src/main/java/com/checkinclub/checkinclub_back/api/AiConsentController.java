package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.ai.eventlog.service.AiConsentService;
import com.checkinclub.checkinclub_back.domain.ai.eventlog.service.AiConsentService.ConsentState;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import com.checkinclub.checkinclub_back.global.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users/me/ai-consent")
@RequiredArgsConstructor
public class AiConsentController {

    private final AiConsentService consentService;

    public record ConsentRequest(Boolean trainingConsent) {}

    @GetMapping
    public ResponseEntity<ApiResponse<ConsentState>> getConsent() {
        Long userId = SecurityUtil.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.success(consentService.get(userId), "AI 학습 동의 상태예요."));
    }

    @PutMapping
    public ResponseEntity<ApiResponse<ConsentState>> updateConsent(@RequestBody ConsentRequest request) {
        Long userId = SecurityUtil.getCurrentUserId();
        ConsentState state = consentService.update(userId, request.trainingConsent());
        return ResponseEntity.ok(ApiResponse.success(state,
                state.trainingConsent() ? "AI 학습에 동의했어요." : "AI 학습 동의를 거뒀어요."));
    }
}
