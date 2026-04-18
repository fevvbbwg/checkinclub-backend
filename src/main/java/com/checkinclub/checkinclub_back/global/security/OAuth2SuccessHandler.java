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
        Map<String, Object> attributes = oAuth2User.getAttributes();

        String extractedEmail = null;
        String nickname = "신규 레이서";

        // 1. 서비스 제공자 구분
        // 카카오는 attributes에 "kakao_account"가 있음
        if (attributes.containsKey("kakao_account")) {
            Map<String, Object> kakaoAccount = (Map<String, Object>) attributes.get("kakao_account");
            extractedEmail = (String) kakaoAccount.get("email");

            Map<String, Object> profile = (Map<String, Object>) kakaoAccount.get("profile");
            if (profile != null) {
                nickname = (String) profile.get("nickname");
            }

            // [수정] 이메일이 없는 경우 임시 이메일 생성
            if (extractedEmail == null || extractedEmail.isEmpty()) {
                extractedEmail = "kakao_" + attributes.get("id") + "@kakao.com";
            }
        } else {
            // 구글 등 일반적인 경우
            extractedEmail = (String) attributes.get("email");
            nickname = (String) attributes.getOrDefault("name", "레이서");
        }

        // 만약 여기까지 왔는데도 이메일이 없다면 최후의 수단으로 ID 사용
        if (extractedEmail == null) {
            extractedEmail = "user_" + attributes.getOrDefault("sub", attributes.getOrDefault("id", "unknown")) + "@social.com";
        }

        final String targetEmail = extractedEmail;
        final String finalNickname = nickname;

        // 2. 유저 조회 및 저장 (이미 UserService에서 저장했을 것이므로 findByEmail이 성공할 확률이 높음)
        User user = userRepository.findByEmail(targetEmail)
                .orElseGet(() -> {
                    User newUser = User.builder()
                            .email(targetEmail)
                            .username(targetEmail)
                            .nickname(finalNickname)
                            .passwordHash("SOCIAL_LOGIN")
                            .role("ROLE_USER") // Spring Security 관례상 ROLE_ 붙여주는 것이 좋습니다.
                            .build();
                    return userRepository.save(newUser);
                });

        // 3. JWT 토큰 생성
        String accessToken = jwtTokenProvider.createToken(
                user.getUsername(),
                user.getId(),
                user.getRole()
        );

        // 4. 리다이렉트 URL 설정
        // 구글 로그인이 안 되는 것처럼 보이는 이유는 "exp:http://..." 형식이 브라우저에서 올바르지 않기 때문일 수 있습니다.
        // Expo Go 앱으로 보낼 때는 "exp://localhost:8081" 형식을 사용합니다.
        String targetUrl = UriComponentsBuilder.fromUriString("http://localhost:8081/main/MainScreen")
                .queryParam("token", accessToken)
                .build().toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
