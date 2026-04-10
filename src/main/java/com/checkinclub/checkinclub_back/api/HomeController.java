package com.checkinclub.checkinclub_back.api;


import com.checkinclub.checkinclub_back.domain.personal.home.dto.HomeResponse;
import com.checkinclub.checkinclub_back.domain.personal.home.service.HomeService;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import com.checkinclub.checkinclub_back.global.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/home")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class HomeController {

    private final HomeService homeService;


    @GetMapping
    public ResponseEntity<ApiResponse<HomeResponse>> getDashboard() {
        Long userId = SecurityUtil.getCurrentUserId();
        HomeResponse response = homeService.getDashboard(userId);
        return ResponseEntity.ok(
                ApiResponse.success(response, "오늘의 레이스 현황입니다.")
        );
    }
}
