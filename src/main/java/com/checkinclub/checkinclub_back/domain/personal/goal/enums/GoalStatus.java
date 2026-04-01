package com.checkinclub.checkinclub_back.domain.personal.goal.enums;

public enum GoalStatus {
    ACTIVE,     // 진행 중
    PAUSED,     // 일시 정지
    COMPLETED,  // 완료
    DELETED     // 삭제됨 (Soft Delete용)
}