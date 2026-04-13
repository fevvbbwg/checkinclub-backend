package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.personal.profile.dto.response.ProfileResponse;
import com.checkinclub.checkinclub_back.domain.personal.profile.service.ProfileQueryService;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import com.checkinclub.checkinclub_back.global.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/profile")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProfileController {

    private final ProfileQueryService profileQueryService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<ProfileResponse>> getMyProfile() {
        Long userId = SecurityUtil.getCurrentUserId();
        ProfileResponse response = profileQueryService.getMyProfile(userId);
        return ResponseEntity.ok(ApiResponse.success(response, "프로필 정보를 조회했습니다."));
    }
}
