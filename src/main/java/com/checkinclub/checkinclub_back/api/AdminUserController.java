package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.personal.user.dto.response.AdminUserResponse;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<AdminUserResponse>> getAllUsersForAdmin() {
        List<AdminUserResponse> responses = userRepository.findAll().stream()
                .map(AdminUserResponse::from)
                .toList();
        return ResponseEntity.ok(responses);
    }
}