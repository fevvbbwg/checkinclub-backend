package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import com.checkinclub.checkinclub_back.dto.request.PasswordFindRequest;
import com.checkinclub.checkinclub_back.dto.request.PasswordVerifyRequest;
import com.checkinclub.checkinclub_back.domain.personal.user.dto.request.LoginRequest;
import com.checkinclub.checkinclub_back.service.MailService;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import com.checkinclub.checkinclub_back.global.security.JwtTokenProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder; // 추가된 임포트
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "Auth", description = "인증 관련 API")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final MailService mailService;
    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder; // 1. 정석 검증을 위해 주입

    @Operation(summary = "로그인 및 토큰 발급")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login(@RequestBody LoginRequest request) {
        // 1. DB에서 사용자 조회 (username 기준)
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("존재하지 않는 사용자입니다."));

        // 2. [정석] PasswordEncoder를 사용하여 암호화된 비밀번호 검증
        // .equals() 대신 matches()를 사용해야 실제 암호화 로직과 대조됩니다.
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("비밀번호가 일치하지 않습니다.");
        }

        // 3. [핵심] 진짜 JWT 생성 (OAuth2SuccessHandler와 동일한 규격)
        String accessToken = jwtTokenProvider.createToken(
                user.getUsername(),
                user.getId(),
                user.getRole()
        );

        Map<String, String> response = new HashMap<>();
        response.put("accessToken", accessToken);

        return ResponseEntity.ok(ApiResponse.success(response, "로그인에 성공했습니다."));
    }

    @Operation(summary = "비밀번호 찾기 메일 발송")
    @PostMapping("/password-find")
    public ResponseEntity<String> sendCode(@RequestBody PasswordFindRequest request) {
        try {
            String code = mailService.generateCode();
            mailService.sendVerificationEmail(request.getEmail(), code);
            return ResponseEntity.ok("인증 메일이 발송되었습니다.");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("메일 발송 실패: " + e.getMessage());
        }
    }

    @Operation(summary = "인증 코드 검증")
    @PostMapping("/password-verify")
    public ResponseEntity<String> verifyCode(@RequestBody PasswordVerifyRequest request) {
        if (mailService.verifyCode(request.getEmail(), request.getCode())) {
            return ResponseEntity.ok("인증에 성공했습니다.");
        } else {
            return ResponseEntity.badRequest().body("인증 코드가 일치하지 않습니다.");
        }
    }
}