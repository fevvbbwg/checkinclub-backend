package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.dto.response.AdminSystemStatusResponse;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/system")
public class AdminSystemController {

    @GetMapping("/status")
    public ResponseEntity<ApiResponse<AdminSystemStatusResponse>> getSystemStatus() {
        AdminSystemStatusResponse response = AdminSystemStatusResponse.builder()
                .cpuUsage(8.5)
                .memoryUsage(42.3)
                .uptime("14일 8시간 22분")
                .tasks(List.of(
                        AdminSystemStatusResponse.TaskStatus.builder().name("오늘 할 일 배정").status("NORMAL").lastRun("00:00").build(),
                        AdminSystemStatusResponse.TaskStatus.builder().name("미완료 실패 처리").status("NORMAL").lastRun("01:00").build(),
                        AdminSystemStatusResponse.TaskStatus.builder().name("AI 도움 준비").status("NORMAL").lastRun("06:00").build(),
                        AdminSystemStatusResponse.TaskStatus.builder().name("최종 결과 계산").status("NORMAL").lastRun("23:59").build(),
                        AdminSystemStatusResponse.TaskStatus.builder().name("푸시 알림 발송").status("NORMAL").lastRun("수시").build()
                ))
                .build();

        return ResponseEntity.ok(ApiResponse.success(response, "시스템 및 스케줄러 상태 조회 성공"));
    }
}