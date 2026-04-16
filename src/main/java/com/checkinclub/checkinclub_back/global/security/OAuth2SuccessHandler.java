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
import java.util.Map;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtTokenProvider jwtTokenProvider;
    private final UserRepository userRepository;
    /*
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
        String targetUrl = UriComponentsBuilder.fromUriString(/*"http://localhost:8082/swagger-ui/index.html""http://localhost:8081/main/MainScreen")
                .queryParam("token", accessToken)
                .build().toUriString();

        /* * [B] 실제 프론트엔드(Expo) 연동용 주소:
         * 프론트엔드 담당자가 버튼 작업을 완료하면 위 [A] 주소를 주석 처리하고 아래 코드를 활성화하세요.
         * * String targetUrl = UriComponentsBuilder.fromUriString("exp://localhost:8081")
         * .queryParam("token", accessToken)
         * .build().toUriString();


        // 5. 리다이렉트 실행
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
         */
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String extractedEmail = null;
        String nickname = "신규 레이서"; // 기본 닉네임 설정

        // 1. 서비스 제공자별 정보 추출 (이메일 및 닉네임)
        if (oAuth2User.getAttributes().containsKey("email")) {
            extractedEmail = oAuth2User.getAttribute("email");
            // 구글 등은 "name" 키를 사용하므로 안전하게 처리
            nickname = oAuth2User.getAttribute("name") != null ? oAuth2User.getAttribute("name") : "구글 레이서";
        } else if (oAuth2User.getAttributes().containsKey("kakao_account")) {
            Map<String, Object> kakaoAccount = (Map<String, Object>) oAuth2User.getAttribute("kakao_account");
            if (kakaoAccount != null) {
                extractedEmail = (String) kakaoAccount.get("email");

                // 카카오 닉네임 추출
                Map<String, Object> profile = (Map<String, Object>) kakaoAccount.get("profile");
                if (profile != null) {
                    nickname = (String) profile.get("nickname");
                }
            }
        }

        if (extractedEmail == null) {
            throw new IllegalArgumentException("이메일 정보를 가져올 수 없습니다.");
        }

        final String targetEmail = extractedEmail;
        final String finalNickname = nickname;

        // OAuth2SuccessHandler.java 내부의 신규 유저 생성 부분
        User user = userRepository.findByEmail(targetEmail)
                .orElseGet(() -> {
                    User newUser = User.builder()
                            .email(targetEmail)
                            .username(targetEmail)
                            .nickname(finalNickname != null ? finalNickname : "신규 레이서") // 닉네임 누락 방지
                            .passwordHash("SOCIAL_LOGIN")
                            .role("USER")
                            .build();
                    return userRepository.save(newUser);
                });

        // 3. JWT 토큰 생성 및 리다이렉트 (기존과 동일)
        String accessToken = jwtTokenProvider.createToken(
                user.getUsername(),
                user.getId(),
                user.getRole()
        );

        String targetUrl = UriComponentsBuilder.fromUriString("http://localhost:8081/main/MainScreen")
                .queryParam("token", accessToken)
                .build().toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
