package com.checkinclub.checkinclub_back.global.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Slf4j
public class SecurityUtil {

    private SecurityUtil() {}

    public static Long getCurrentUserId() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("인증 정보가 없습니다.");
        }
        Object principal = authentication.getPrincipal();

        log.debug("Principal 타입: {}", principal.getClass().getName());
        log.debug("Principal 값: {}", principal);

        if (authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            return userDetails.getUserId();
        }if (principal instanceof String) {
            log.error("principal이 String임: {} → CustomUserDetails가 아님!", principal);
            throw new RuntimeException("사용자 정보를 찾을 수 없습니다. 로그인 상태를 확인해주세요.");
        }

        log.error("알 수 없는 principal 타입: {}", principal.getClass().getName());
        throw new RuntimeException("사용자 정보를 찾을 수 없습니다.");
    }

}