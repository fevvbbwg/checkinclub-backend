package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.dto.response.AdminSystemStatusResponse;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.management.ManagementFactory;
import java.time.Duration;
import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/admin/system")
public class AdminSystemController {

    @GetMapping("/status")
    public ResponseEntity<ApiResponse<AdminSystemStatusResponse>> getSystemStatus() {
        var os = ManagementFactory.getOperatingSystemMXBean();
        double cpuUsage = os instanceof com.sun.management.OperatingSystemMXBean extended
                ? roundPercent(extended.getCpuLoad() * 100)
                : 0;
        Runtime runtime = Runtime.getRuntime();
        double memoryUsage = runtime.maxMemory() > 0
                ? roundPercent((double) (runtime.totalMemory() - runtime.freeMemory()) / runtime.maxMemory() * 100)
                : 0;
        String uptime = formatUptime(ManagementFactory.getRuntimeMXBean().getUptime());

        AdminSystemStatusResponse response = AdminSystemStatusResponse.builder()
                .cpuUsage(cpuUsage)
                .memoryUsage(memoryUsage)
                .uptime(uptime)
                .tasks(List.of())
                .build();
        return ResponseEntity.ok(ApiResponse.success(response, "시스템 상태 조회 성공"));
    }

    private static double roundPercent(double value) {
        if (!Double.isFinite(value) || value < 0) return 0;
        return Math.round(value * 10.0) / 10.0;
    }

    private static String formatUptime(long uptimeMillis) {
        Duration duration = Duration.ofMillis(uptimeMillis);
        long days = duration.toDays();
        long hours = duration.toHoursPart();
        long minutes = duration.toMinutesPart();
        return String.format(Locale.ROOT, "%d일 %d시간 %d분", days, hours, minutes);
    }
}
