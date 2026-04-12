package com.checkinclub.checkinclub_back.service;

import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);
        Map<String, Object> attributes = oAuth2User.getAttributes();

        // 구글 정보 추출 (이름, 이메일, 프로필 사진)
        String email = (String) attributes.get("email");
        String name = (String) attributes.get("name");
        String picture = (String) attributes.get("picture");

        saveOrUpdate(email, name, picture);

        return oAuth2User;
    }

    private void saveOrUpdate(String email, String name, String picture) {
        // 이미 가입된 이메일인지 확인
        userRepository.findByEmail(email)
                .map(entity -> {
                    // 기존 유저가 있다면 이름과 프로필 사진 정도만 최신화
                    entity.setNickname(name);
                    entity.setProfileImageUrl(picture);
                    return entity;
                })
                .orElseGet(() -> {
                    // 신규 유저라면 승민 님 엔티티의 @Builder를 사용하여 생성
                    User newUser = User.builder()
                            .username(email)          // username은 고유해야 하므로 이메일로 설정
                            .email(email)             // 이메일 저장
                            .nickname(name)           // 구글 이름을 닉네임으로 설정
                            .passwordHash("OAUTH_USER") // 소셜 로그인은 비번이 필요 없지만 nullable=false라 임의값 세팅
                            .role("ROLE_USER")        // 기본 권한 설정
                            .profileImageUrl(picture) // 구글 프로필 사진 연결
                            .build();

                    return userRepository.save(newUser);
                });
    }
}