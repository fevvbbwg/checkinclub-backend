package com.checkinclub.checkinclub_back.domain.ai.memory.enums;

public enum MemoryKind {
    TIME_PREFERENCE,   // 주로 체크인하는 시간대
    WEEKDAY_PATTERN,   // 요일별 완수율 차이
    MOMENTUM,          // 최근 흐름 (오르는 중 / 내려가는 중)
    TASK_TYPE,         // 할 일 종류별 완수율 차이
    COMPLETION_RATE,   // 최근 완수율
    USER_NOTE          // 사용자가 직접 알려 준 것
}
