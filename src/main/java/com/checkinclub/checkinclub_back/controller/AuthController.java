package com.checkinclub.checkinclub_back.controller;

import com.checkinclub.checkinclub_back.dto.request.PasswordFindRequest;
import com.checkinclub.checkinclub_back.dto.request.PasswordVerifyRequest;
import com.checkinclub.checkinclub_back.service.MailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Auth", description = "인증 관련 API")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final MailService mailService;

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