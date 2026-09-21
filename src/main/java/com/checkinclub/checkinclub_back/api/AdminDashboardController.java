package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.dto.response.AdminDashboardResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    @GetMapping("/summary")
    public ResponseEntity<AdminDashboardResponse> getDashboardSummary() {
        AdminDashboardResponse summary = AdminDashboardResponse.builder()
                .totalUsers(9)
                .todayCheckins(128)
                .activeCrews(12)
                .systemLoad(8.5)
                .build();

        return ResponseEntity.ok(summary);
    }
}