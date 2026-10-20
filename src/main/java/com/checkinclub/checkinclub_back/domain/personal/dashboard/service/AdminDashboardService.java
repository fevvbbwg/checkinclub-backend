package com.checkinclub.checkinclub_back.domain.personal.dashboard.service;

import com.checkinclub.checkinclub_back.domain.personal.checkin.repository.CheckInRepository;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import com.checkinclub.checkinclub_back.domain.social.crew.enums.CrewStatus;
import com.checkinclub.checkinclub_back.domain.social.crew.repository.CrewRepository;
import com.checkinclub.checkinclub_back.dto.response.AdminDashboardResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminDashboardService {

    private final UserRepository userRepository;
    private final CheckInRepository checkInRepository;
    private final CrewRepository crewRepository;

    public AdminDashboardResponse getDashboardSummary() {
        // 1. 서비스 전체 유저 수
        long totalUsers = userRepository.count();

        // 2. 오늘 시스템 전체 체크인 수 (CheckInRepository에 해당 메서드가 없을 경우 전체 count()로 대체 가능)
        long todayCheckins = checkInRepository.countByCheckinDate(LocalDate.now());

        // 3. 현재 운영/활성화된 크루 수
        long activeCrews = crewRepository.countByStatus(CrewStatus.RECRUITING) +
                crewRepository.countByStatus(CrewStatus.WAITING_TO_START) +
                crewRepository.countByStatus(CrewStatus.IN_PROGRESS);

        var os = java.lang.management.ManagementFactory.getOperatingSystemMXBean();
        double cpuLoad = os instanceof com.sun.management.OperatingSystemMXBean extended ? extended.getCpuLoad() : -1;
        Double systemLoad = !Double.isFinite(cpuLoad) || cpuLoad < 0 ? null : Math.round(cpuLoad * 1000.0) / 10.0;

        return AdminDashboardResponse.builder()
                .totalUsers((int) totalUsers)
                .todayCheckins((int) todayCheckins)
                .activeCrews((int) activeCrews)
                .systemLoad(systemLoad)
                .build();
    }
}
