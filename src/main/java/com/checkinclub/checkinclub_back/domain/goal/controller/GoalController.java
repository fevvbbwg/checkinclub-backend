//package com.checkinclub.checkinclub_back.domain.goal.controller;
//
//import com.checkinclub.checkinclub_back.domain.goal.dto.request.GoalCreateRequest;
//import com.checkinclub.checkinclub_back.domain.goal.dto.response.GoalResponse;
//import com.checkinclub.checkinclub_back.domain.goal.service.GoalService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/goals")
//@RequiredArgsConstructor
//public class GoalController {
//
//    private final GoalService goalService;
//
//    // 1. 레이스(목표) 수동 생성
//    @PostMapping
//    public ResponseEntity<GoalResponse> createGoal(@RequestBody GoalCreateRequest request) {
//        GoalResponse response = goalService.createGoal(request);
//        return ResponseEntity.ok(response);
//    }
//
//    // 2. 특정 레이서(사용자)의 전체 레이스 목록 조회
//    @GetMapping("/users/{userId}")
//    public ResponseEntity<List<GoalResponse>> getUserGoals(@PathVariable Long userId) {
//        List<GoalResponse> responses = goalService.getUserGoals(userId);
//        return ResponseEntity.ok(responses);
//    }
//
//    // 3. 레이스 상세 정보 조회
//    @GetMapping("/{goalId}")
//    public ResponseEntity<GoalResponse> getGoalById(@PathVariable Long goalId) {
//        GoalResponse response = goalService.getGoalById(goalId);
//        return ResponseEntity.ok(response);
//    }
//
//    // 4. 레이스 시작 및 재시작 (복귀 모드 해제)
//    @PatchMapping("/{goalId}/start")
//    public ResponseEntity<GoalResponse> startGoal(@PathVariable Long goalId) {
//        GoalResponse response = goalService.startGoal(goalId);
//        return ResponseEntity.ok(response);
//    }
//
//    // 5. 레이스 일시정지 (엔진 과열 시)
//    @PatchMapping("/{goalId}/pause")
//    public ResponseEntity<Void> pauseGoal(@PathVariable Long goalId) {
//        goalService.pauseGoal(goalId);
//        return ResponseEntity.ok().build();
//    }
//
//    // 6. 레이스 완주 처리
//    @PatchMapping("/{goalId}/complete")
//    public ResponseEntity<GoalResponse> completeGoal(@PathVariable Long goalId) {
//        GoalResponse response = goalService.completeGoal(goalId);
//        return ResponseEntity.ok(response);
//    }
//}
package com.checkinclub.checkinclub_back.domain.goal.controller;

import com.checkinclub.checkinclub_back.domain.goal.dto.request.GoalCreateRequest;
import com.checkinclub.checkinclub_back.domain.goal.dto.response.GoalResponse;
import com.checkinclub.checkinclub_back.domain.goal.service.GoalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/goals")
@RequiredArgsConstructor
public class GoalController {

    private final GoalService goalService;

    // 1. 목표 생성 (POST /goals)
    @PostMapping
    public ResponseEntity<GoalResponse> createGoal(@RequestBody GoalCreateRequest request) {
        return ResponseEntity.ok(goalService.createGoal(request));
    }

    // 2. 특정 사용자의 목표 목록 조회 (GET /goals/users/{userId})
    @GetMapping("/users/{userId}")
    public ResponseEntity<List<GoalResponse>> getUserGoals(@PathVariable Long userId) {
        return ResponseEntity.ok(goalService.getUserGoals(userId));
    }

    // 3. 목표 상세 조회 (GET /goals/{goalId})
    @GetMapping("/{goalId}")
    public ResponseEntity<GoalResponse> getGoalById(@PathVariable Long goalId) {
        return ResponseEntity.ok(goalService.getGoalById(goalId));
    }

    // [추가] 4. 목표 수정 (PATCH /goals/{goalId})
    @PatchMapping("/{goalId}")
    public ResponseEntity<GoalResponse> updateGoal(@PathVariable Long goalId, @RequestBody GoalCreateRequest request) {
        return ResponseEntity.ok(goalService.updateGoal(goalId, request));
    }

    // [추가] 5. 목표 삭제 (DELETE /goals/{goalId})
    @DeleteMapping("/{goalId}")
    public ResponseEntity<Void> deleteGoal(@PathVariable Long goalId) {
        goalService.deleteGoal(goalId);
        return ResponseEntity.noContent().build();
    }

    // --- 기존 레이싱 제어 ---

    @PatchMapping("/{goalId}/start")
    public ResponseEntity<GoalResponse> startGoal(@PathVariable Long goalId) {
        return ResponseEntity.ok(goalService.startGoal(goalId));
    }

    @PatchMapping("/{goalId}/pause")
    public ResponseEntity<Void> pauseGoal(@PathVariable Long goalId) {
        goalService.pauseGoal(goalId);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{goalId}/complete")
    public ResponseEntity<GoalResponse> completeGoal(@PathVariable Long goalId) {
        return ResponseEntity.ok(goalService.completeGoal(goalId));
    }
}
