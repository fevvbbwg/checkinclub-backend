//package com.checkinclub.checkinclub_back.domain.user.service;
//
//
//import com.checkinclub.checkinclub_back.domain.user.dto.response.UserResponse;
//import com.checkinclub.checkinclub_back.domain.user.entity.User;
//import com.checkinclub.checkinclub_back.domain.user.dto.request.LoginRequest;
//import com.checkinclub.checkinclub_back.domain.user.dto.request.SignupRequest;
//import com.checkinclub.checkinclub_back.domain.user.dto.response.UserResponse;
//import com.checkinclub.checkinclub_back.domain.user.repository.UserRepository;
//import com.checkinclub.checkinclub_back.global.security.JwtTokenProvider;
//import lombok.RequiredArgsConstructor;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.BadCredentialsException;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//@Service
//@RequiredArgsConstructor
//public class UserService {
//
//    private final UserRepository userRepository;
//    private final PasswordEncoder passwordEncoder;
//    private final JwtTokenProvider jwtTokenProvider;
//    private final AuthenticationManager authenticationManager;
//
//    @Transactional
//    public UserResponse createUser(SignupRequest signupRequest) {
//        if (userRepository.existsByUsername(signupRequest.getUsername())) {
//            throw new RuntimeException("이미 존재하는 사용자 이름입니다.");
//        }
//
//        User user = User.builder()
//                .username(signupRequest.getUsername())
//                .passwordHash(passwordEncoder.encode(signupRequest.getPassword()))
//                .email(signupRequest.getEmail())
//                .role("ROLE_USER")
//                .build();
//
//        User saved = userRepository.save(user);
//
//        return new UserResponse(
//                null,
//                "Bear",
//                saved.getUsername(),
//                saved.getEmail()
//        );
//    }
//
//    public UserResponse login(LoginRequest loginRequest){
//
//        try {
//            Authentication authentication = authenticationManager.authenticate(
//                    new UsernamePasswordAuthenticationToken(
//                            loginRequest.getUsername(),
//                            loginRequest.getPassword())
//                    );
//
//            org.springframework.security.core.userdetails.User principal =
//                    (org.springframework.security.core.userdetails.User) authentication.getPrincipal();
//
//            String role = principal.getAuthorities().stream()
//                    .findFirst()
//                    .map(Object::toString)
//                    .orElse("ROLE_USER");
//
//            String token = jwtTokenProvider.createToken(principal.getUsername() , role);
//
//            User user = userRepository.findByUsername(loginRequest.getUsername())
//                    .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));
//
//            return new UserResponse(token , "Bear" , user.getUsername(), user.getEmail());
//
//
//        } catch(BadCredentialsException e) {
//            throw new RuntimeException("잘못된 사용자 이름 또는 비밀번호입니다. ");
//        }
//
//    }
//
//}
package com.checkinclub.checkinclub_back.domain.user.service;

import com.checkinclub.checkinclub_back.domain.user.dto.request.LoginRequest;
import com.checkinclub.checkinclub_back.domain.user.dto.request.SignupRequest;
import com.checkinclub.checkinclub_back.domain.user.dto.response.UserResponse;
import com.checkinclub.checkinclub_back.domain.user.entity.User;
import com.checkinclub.checkinclub_back.domain.user.repository.UserRepository;
import com.checkinclub.checkinclub_back.global.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public UserResponse createUser(SignupRequest signupRequest) {
        if (userRepository.existsByUsername(signupRequest.getUsername())) {
            throw new RuntimeException("이미 존재하는 사용자 이름입니다.");
        }

        // 모든 필수 필드(NOT NULL)를 빌더에서 확실히 채워줌
        User user = User.builder()
                .username(signupRequest.getUsername())
                .passwordHash(passwordEncoder.encode(signupRequest.getPassword()))
                .email(signupRequest.getEmail())
                .role("ROLE_USER")
                .vehicleLevel(1)
                .energy(100)
                .vehicleName("starter cart")
                .totalDistance(0L)
                .currentStreak(0)
                .longestStreak(0)
                .consecutiveFailures(0)
                .recoveryMode(false)
                .aiAnalysisScore(BigDecimal.valueOf(1.00))
                .morningBriefingTime(LocalTime.of(9, 0))
                .build();

        User saved = userRepository.save(user);

        return new UserResponse(
                null,
                "Bearer",
                saved.getUsername(),
                saved.getEmail()
        );
    }

    public UserResponse login(LoginRequest loginRequest){
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword())
            );

            org.springframework.security.core.userdetails.User principal =
                    (org.springframework.security.core.userdetails.User) authentication.getPrincipal();

            String role = principal.getAuthorities().stream()
                    .findFirst()
                    .map(Object::toString)
                    .orElse("ROLE_USER");

            String token = jwtTokenProvider.createToken(principal.getUsername() , role);

            User user = userRepository.findByUsername(loginRequest.getUsername())
                    .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

            return new UserResponse(token , "Bearer" , user.getUsername(), user.getEmail());

        } catch(BadCredentialsException e) {
            throw new RuntimeException("잘못된 사용자 이름 또는 비밀번호입니다.");
        }
    }
}