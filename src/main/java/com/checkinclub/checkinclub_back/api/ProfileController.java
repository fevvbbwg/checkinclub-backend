package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.dto.response.ProfileResponseDTO;
import com.checkinclub.checkinclub_back.domain.personal.profile.dto.request.ProfileUpdateDto;
import com.checkinclub.checkinclub_back.service.ProfileService;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import com.checkinclub.checkinclub_back.global.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<ProfileResponseDTO>> getMyProfile() {
        Long userId = SecurityUtil.getCurrentUserId();
        ProfileResponseDTO response = profileService.getProfileData(userId);
        return ResponseEntity.ok(ApiResponse.success(response, "프로필 정보를 조회했습니다."));
    }

    @PatchMapping("/me")
    public ResponseEntity<ApiResponse<String>> updateMyProfile(@RequestBody ProfileUpdateDto updateDto) {
        Long userId = SecurityUtil.getCurrentUserId();
        profileService.updateProfile(userId, updateDto);
        return ResponseEntity.ok(ApiResponse.success(null, "프로필이 성공적으로 업데이트되었습니다."));
    }

    // 🏁 [추가] 앱에서 "체크인" 버튼 누를 때 호출
    @PostMapping("/checkin")
    public ResponseEntity<ApiResponse<String>> checkin() {
        Long userId = SecurityUtil.getCurrentUserId();
        profileService.processCheckinSuccess(userId);
        return ResponseEntity.ok(ApiResponse.success(null, "체크인 성공! 레이서 스탯이 상승했습니다."));
    }

    @PostMapping("/add-xp")
    public ResponseEntity<ApiResponse<String>> addXp(@RequestParam(defaultValue = "50") int amount) {
        Long userId = SecurityUtil.getCurrentUserId();
        profileService.addExperience(userId, amount);
        return ResponseEntity.ok(ApiResponse.success(null, amount + " XP를 획득했습니다!"));
    }
}