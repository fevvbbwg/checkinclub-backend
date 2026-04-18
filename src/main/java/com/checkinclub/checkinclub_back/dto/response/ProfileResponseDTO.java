package com.checkinclub.checkinclub_back.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileResponseDTO {
    private Long userId;
    private String nickname;    // ✨ 추가 확인
    private String userHandle;
    private int vehicleLevel;
    private String vehicleName;
    private int currentXp;
    private int maxXp;
    private List<StatDTO> stats;

    @Getter
    @AllArgsConstructor
    public static class StatDTO {
        private String value;
        private String label;
    }
}