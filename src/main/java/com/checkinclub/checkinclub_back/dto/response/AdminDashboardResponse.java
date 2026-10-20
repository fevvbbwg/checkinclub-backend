package com.checkinclub.checkinclub_back.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardResponse {
    private long totalUsers;       // 총 회원 수
    private long todayCheckins;    // 오늘 체크인 수
    private long activeCrews;      // 활성 크루 수
    private Double systemLoad;     // 시스템 부하율 (%), 측정 불가 시 null
}
