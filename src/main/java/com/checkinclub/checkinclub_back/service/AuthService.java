package com.checkinclub.checkinclub_back.service;

import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import com.checkinclub.checkinclub_back.dto.request.LoginRequest;
import com.checkinclub.checkinclub_back.dto.request.SignupRequest;
import com.checkinclub.checkinclub_back.dto.response.AuthResponse;
import com.checkinclub.checkinclub_back.global.security.CustomUserDetails;
import com.checkinclub.checkinclub_back.global.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public void signup(SignupRequest signupRequest) {
        if (userRepository.existsByUsername(signupRequest.getUsername())) {
            throw new RuntimeException("이미 존재하는 사용자 이름입니다.");
        }

        User user = User.builder()
                .username(signupRequest.getUsername())
                .passwordHash(passwordEncoder.encode(signupRequest.getPassword()))
                .email(signupRequest.getUsername() + "@legacy.local")
                .role("ROLE_USER")
                .nickname(signupRequest.getName())
                .vehicleLevel(1)
                .energy(100)
                .vehicleName("starter cart")
                .totalDistance(0L)
                .currentStreak(0)
                .longestStreak(0)
                .consecutiveFailures(0)
                .recoveryMode(false)
                .build();

        userRepository.save(user);
    }

    public AuthResponse login(LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword())
            );

            CustomUserDetails principal =
                    (CustomUserDetails) authentication.getPrincipal();

            User user = userRepository.findByUsername(principal.getUsername())
                    .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

            String token = jwtTokenProvider.createToken(
                    principal.getUsername(),
                    user.getId(),
                    user.getRole()
            );

            return new AuthResponse(token, "Bearer", user.getUsername(), user.getNickname());
        } catch (BadCredentialsException e) {
            throw new RuntimeException("잘못된 사용자 이름 또는 비밀번호입니다.");
        }
    }
}