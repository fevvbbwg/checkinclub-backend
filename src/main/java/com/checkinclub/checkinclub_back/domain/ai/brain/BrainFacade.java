package com.checkinclub.checkinclub_back.domain.ai.brain;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

/** 업무 서비스가 두뇌를 부르는 단일 진입점 */
@Component
public class BrainFacade {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final ContextAssembler assembler;

    public BrainFacade(List<ContextSource> sources) {
        this.assembler = new ContextAssembler(sources, new ContextPlanner());
    }

    /** 목적과 질문에 맞는 근거를 고른다 */
    public ContextBundle recall(BrainPurpose purpose, Long userId, String question) {
        return assembler.assemble(purpose, userId, question, LocalDate.now(SEOUL));
    }
}
