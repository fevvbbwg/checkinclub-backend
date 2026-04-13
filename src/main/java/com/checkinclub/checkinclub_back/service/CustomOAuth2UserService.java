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

        // 어느 소셜 서비스인지 확인 (google, kakao)
        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        Map<String, Object> attributes = oAuth2User.getAttributes();

        String email = "";
        String name = "";
        String picture = "";

        if ("google".equals(registrationId)) {
            email = (String) attributes.get("email");
            name = (String) attributes.get("name");
            picture = (String) attributes.get("picture");
        }
        else if ("kakao".equals(registrationId)) {
            // 카카오는 kakao_account 내부에 계정 정보가 있고, 그 안에 profile 정보가 있음
            Map<String, Object> kakaoAccount = (Map<String, Object>) attributes.get("kakao_account");
            Map<String, Object> kakaoProfile = (Map<String, Object>) kakaoAccount.get("profile");

            email = (String) kakaoAccount.get("email");
            name = (String) kakaoProfile.get("nickname");
            picture = (String) kakaoProfile.get("profile_image_url");
        }

        saveOrUpdate(email, name, picture);

        return oAuth2User;
    }

    private void saveOrUpdate(String email, String name, String picture) {
        // 이미 가입된 이메일인지 확인 후 업데이트 또는 신규 저장
        userRepository.findByEmail(email)
                .map(entity -> {
                    entity.setNickname(name);
                    entity.setProfileImageUrl(picture);
                    return entity;
                })
                .orElseGet(() -> {
                    User newUser = User.builder()
                            .username(email)
                            .email(email)
                            .nickname(name)
                            .passwordHash("OAUTH_USER")
                            .role("ROLE_USER")
                            .profileImageUrl(picture)
                            .build();
                    return userRepository.save(newUser);
                });
    }
}