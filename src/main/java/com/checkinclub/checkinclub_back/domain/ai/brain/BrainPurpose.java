package com.checkinclub.checkinclub_back.domain.ai.brain;

/** 두뇌를 부르는 목적. 목적마다 쓰는 맥락이 다르다 */
public enum BrainPurpose {
    CHAT,
    BRIEFING,
    MEMORY_EXTRACT   // 대화에서 사실 뽑기
}
