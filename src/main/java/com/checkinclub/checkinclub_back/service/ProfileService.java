package com.checkinclub.checkinclub_back.service;

import com.checkinclub.checkinclub_back.domain.personal.profile.entity.Profile;
import com.checkinclub.checkinclub_back.domain.personal.profile.repository.ProfileRepository;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import com.checkinclub.checkinclub_back.dto.response.ProfileResponseDTO;
import com.checkinclub.checkinclub_back.domain.personal.profile.dto.request.ProfileUpdateDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public ProfileResponseDTO getProfileData(Long memberId) {
        Profile profile = profileRepository.findByMemberId(memberId)
                .orElseThrow(() -> new RuntimeException("프로필을 찾을 수 없습니다."));
        User user = userRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

        List<ProfileResponseDTO.StatDTO> stats = List.of(
                new ProfileResponseDTO.StatDTO(profile.getCurrentStreak() + "일", "연속 체크인"),
                new ProfileResponseDTO.StatDTO(String.valueOf(profile.getCompletedCheckinsCount()), "완료된 목표"),
                new ProfileResponseDTO.StatDTO(profile.getTotalDistance() + "km", "총 주행거리"),
                new ProfileResponseDTO.StatDTO("Lv." + profile.getVehicleLevel(), "엔진 등급")
        );

        return ProfileResponseDTO.builder()
                .userId(memberId)
                .nickname(user.getNickname())
                .userHandle(profile.getUserHandle())
                .vehicleLevel(profile.getVehicleLevel())
                .vehicleName(profile.getVehicleName())
                .currentXp(profile.getCurrentXp())
                .maxXp(profile.getMaxXp())
                .stats(stats)
                .build();
    }

    @Transactional
    public void updateProfile(Long memberId, ProfileUpdateDto updateDto) {
        User user = userRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

        if (updateDto.getNickname() != null) user.setNickname(updateDto.getNickname());
        if (updateDto.getProfileImageUrl() != null) user.setProfileImageUrl(updateDto.getProfileImageUrl());
        if (updateDto.getVehicleName() != null) user.setVehicleName(updateDto.getVehicleName());

        if (updateDto.getUserHandle() != null || updateDto.getVehicleName() != null) {
            profileRepository.findByMemberId(memberId).ifPresent(profile -> {
                if (updateDto.getUserHandle() != null) profile.setUserHandle(updateDto.getUserHandle());
                if (updateDto.getVehicleName() != null) profile.setVehicleName(updateDto.getVehicleName());
            });
        }
    }

    @Transactional
    public void processCheckinSuccess(Long memberId) {
        Profile profile = profileRepository.findByMemberId(memberId)
                .orElseThrow(() -> new RuntimeException("프로필을 찾을 수 없습니다."));

        // 1. 연속 스트릭 증가 및 최고 기록 갱신
        profile.setCurrentStreak(profile.getCurrentStreak() + 1);
        if (profile.getCurrentStreak() > profile.getLongestStreak()) {
            profile.setLongestStreak(profile.getCurrentStreak());
        }

        // 2. 누적 스탯 증가
        profile.setCompletedCheckinsCount(profile.getCompletedCheckinsCount() + 1);
        profile.setTotalDistance(profile.getTotalDistance() + 5);

        // 3. 경험치 20 추가
        addExperience(memberId, 20);
    }

    @Transactional
    public void addExperience(Long memberId, int xpAmount) {
        Profile profile = profileRepository.findByMemberId(memberId)
                .orElseThrow(() -> new RuntimeException("프로필을 찾을 수 없습니다."));

        int updatedXp = profile.getCurrentXp() + xpAmount;

        if (updatedXp >= profile.getMaxXp()) {
            profile.setVehicleLevel(profile.getVehicleLevel() + 1);
            profile.setCurrentXp(updatedXp - profile.getMaxXp());
            updateVehicleNameByLevel(profile);
        } else {
            profile.setCurrentXp(updatedXp);
        }
    }

    private void updateVehicleNameByLevel(Profile profile) {
        int level = profile.getVehicleLevel();
        if (level == 2) profile.setVehicleName("Turbo Cart");
        else if (level == 3) profile.setVehicleName("Street Racer");
        else if (level >= 5) profile.setVehicleName("Formula One Machine");
    }
}