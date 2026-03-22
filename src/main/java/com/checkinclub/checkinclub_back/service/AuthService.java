package com.checkinclub.checkinclub_back.service;


import com.checkinclub.checkinclub_back.entity.User;
import com.checkinclub.checkinclub_back.dto.request.LoginRequest;
import com.checkinclub.checkinclub_back.dto.request.SignupRequest;
import com.checkinclub.checkinclub_back.dto.response.AuthResponse;
import com.checkinclub.checkinclub_back.repository.UserRepository;
import com.checkinclub.checkinclub_back.security.JwtTokenProvider;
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
        if(userRepository.existsByUsername(signupRequest.getUsername())) {
            throw new RuntimeException("이미 존재하는 사용자 이름입니다.");
        }


        User user = User.builder()
                .username(signupRequest.getUsername())
                .password(passwordEncoder.encode(signupRequest.getPassword()))
                .name(signupRequest.getName())
                .role("ROLE_USER")
                .build();

        userRepository.save(user);

    }

    public AuthResponse login(LoginRequest loginRequest){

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

            return new AuthResponse(token , "Bear" , user.getUsername(), user.getName());


        } catch(BadCredentialsException e) {
            throw new RuntimeException("잘못된 사용자 이름 또는 비밀번호입니다. ");
        }

    }

}