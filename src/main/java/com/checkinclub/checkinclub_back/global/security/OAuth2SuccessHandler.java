package com.checkinclub.checkinclub_back.global.security;

import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtTokenProvider jwtTokenProvider;
    private final UserRepository userRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        // 1. 구글로부터 받은 인증 정보에서 이메일 추출
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email");

        // 2. DB에서 유저 정보 조회
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        // 3. JWT 토큰 생성
        String accessToken = jwtTokenProvider.createToken(
                user.getUsername(),
                user.getId(),
                user.getRole()
        );

        // 4. 테스트용 리다이렉트 주소 설정 (Swagger)
        // 무한 로딩을 피하기 위해 일반 웹 주소인 Swagger로 토큰을 보냅니다.
        String targetUrl = UriComponentsBuilder.fromUriString("http://localhost:8082/swagger-ui/index.html")
                .queryParam("token", accessToken)
                .build().toUriString();

        /* * [B] 실제 프론트엔드(Expo) 연동용 주소:
         * 프론트엔드 담당자가 버튼 작업을 완료하면 위 [A] 주소를 주석 처리하고 아래 코드를 활성화하세요.
         * * String targetUrl = UriComponentsBuilder.fromUriString("exp://localhost:8081")
         * .queryParam("token", accessToken)
         * .build().toUriString();
         */

        // 5. 리다이렉트 실행
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}