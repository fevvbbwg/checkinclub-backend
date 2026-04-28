package com.checkinclub.checkinclub_back.domain.personal.user.service;

import com.checkinclub.checkinclub_back.domain.personal.user.dto.request.FindIdRequest;
import com.checkinclub.checkinclub_back.domain.personal.user.dto.request.FindPasswordRequest;
import com.checkinclub.checkinclub_back.domain.personal.user.dto.request.LoginRequest;
import com.checkinclub.checkinclub_back.domain.personal.user.dto.request.SignupRequest;
import com.checkinclub.checkinclub_back.domain.personal.user.dto.response.FindIdResponse;
import com.checkinclub.checkinclub_back.domain.personal.user.dto.response.FindPasswordResponse;
import com.checkinclub.checkinclub_back.domain.personal.user.dto.response.UserResponse;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import com.checkinclub.checkinclub_back.domain.personal.profile.entity.Profile;
import com.checkinclub.checkinclub_back.domain.personal.profile.repository.ProfileRepository;
import com.checkinclub.checkinclub_back.global.security.CustomUserDetails;
import com.checkinclub.checkinclub_back.global.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;
    private final ProfileRepository profileRepository; // ⭐ 프로필 자동 생성을 위해 추가

    @Transactional
    public UserResponse createUser(SignupRequest signupRequest) {
        try {
            log.info("회원가입 시도: username={}, email={}", signupRequest.getUsername(), signupRequest.getEmail());

            if (userRepository.existsByUsername(signupRequest.getUsername())) {
                throw new RuntimeException("이미 존재하는 사용자 이름입니다.");
            }

            // 1. 유저 정보 저장
            User user = User.builder()
                    .username(signupRequest.getUsername())
                    .passwordHash(passwordEncoder.encode(signupRequest.getPassword()))
                    .email(signupRequest.getEmail())
                    .role("ROLE_USER")
                    .vehicleLevel(1)
                    .nickname(signupRequest.getNickname())
                    .energy(100)
                    .vehicleName("starter cart")
                    .totalDistance(0L)
                    .currentStreak(0)
                    .longestStreak(0)
                    .consecutiveFailures(0)
                    .recoveryMode(false)
                    .aiAnalysisScore(BigDecimal.valueOf(1.00))
                    .morningBriefingTime(LocalTime.of(9, 0))
                    .phone(normalizePhone(signupRequest.getPhone()))
                    .build();

            User saved = userRepository.save(user);

            // 2. ⭐ [자동화] 회원가입 성공 시 프로필 데이터 자동 생성
            Profile profile = Profile.builder()
                    .memberId(saved.getId())
                    .userHandle("@" + saved.getNickname())
                    .vehicleLevel(1)
                    .vehicleName("starter cart")
                    .currentXp(0)
                    .maxXp(100)
                    .currentStreak(1)
                    .completedCheckinsCount(0)
                    .totalDistance(0.0)
                    .build();

            profileRepository.save(profile);

            log.info("회원가입 및 프로필 생성 성공: userId={}", saved.getId());

            return new UserResponse(null, "Bearer", saved.getUsername(), saved.getEmail());

        } catch (Exception e) {
            log.error("회원가입 중 서버 오류 발생", e);
            throw new RuntimeException("회원가입 처리 중 오류가 발생했습니다.");
        }
    }

    // 🏆 [에러 해결 1] UserController에서 찾는 login 메서드
    public UserResponse login(LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword())
            );

            CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
            User user = userRepository.findByUsername(principal.getUsername())
                    .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

            String token = jwtTokenProvider.createToken(user.getUsername(), user.getId(), user.getRole());

            return new UserResponse(token, "Bearer", user.getUsername(), user.getEmail());

        } catch (BadCredentialsException e) {
            throw new RuntimeException("잘못된 사용자 이름 또는 비밀번호입니다.");
        }
    }

    // 🏆 [에러 해결 2] UserController에서 찾는 findId 메서드
    @Transactional(readOnly = true)
    public FindIdResponse findId(FindIdRequest request) {
        User user = userRepository.findByNicknameAndPhone(request.getUserName(), normalizePhone(request.getPhone()))
                .orElseThrow(() -> new RuntimeException("일치하는 회원 정보를 찾을 수 없습니다."));

        return new FindIdResponse(user.getUsername());
    }

    // 🏆 [에러 해결 3] UserController에서 찾는 resetPassword 메서드
    @Transactional
    public FindPasswordResponse resetPassword(FindPasswordRequest request) {
        User user = userRepository.findByUsernameAndPhone(request.getUserId(), normalizePhone(request.getPhone()))
                .orElseThrow(() -> new RuntimeException("일치하는 회원 정보를 찾을 수 없습니다."));

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));

        return new FindPasswordResponse(true);
    }

    @Transactional
    public void updatePushToken(Long userId, String pushToken) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));
        user.updatePushToken(pushToken);
    }

    private String normalizePhone(String phone) {
        return phone == null ? null : phone.replaceAll("[^0-9]", "");
    }
}
