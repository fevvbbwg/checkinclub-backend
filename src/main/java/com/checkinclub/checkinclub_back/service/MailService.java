package com.checkinclub.checkinclub_back.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender mailSender;

    // 인증번호 임시 저장 (이메일:인증번호)
    private final ConcurrentHashMap<String, String> verificationCodes = new ConcurrentHashMap<>();

    // 6자리 난수 생성
    public String generateCode() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(1000000));
    }

    // 메일 발송
    public void sendVerificationEmail(String toEmail, String code) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setTo(toEmail);
        helper.setSubject("[Check-In-Club] 비밀번호 재설정 인증번호");
        helper.setText("인증번호는 <b>" + code + "</b> 입니다. 5분 내에 입력해주세요.", true);

        mailSender.send(message);
        verificationCodes.put(toEmail, code);
    }

    // 번호 검증
    public boolean verifyCode(String email, String code) {
        return code.equals(verificationCodes.get(email));
    }
}