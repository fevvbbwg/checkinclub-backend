package com.checkinclub.checkinclub_back.domain.personal.report.service;

import com.checkinclub.checkinclub_back.domain.personal.report.entity.ReportContent;
import com.checkinclub.checkinclub_back.domain.personal.report.entity.ReportContent.Insight;
import com.checkinclub.checkinclub_back.domain.personal.report.entity.ReportContent.Persona;
import com.checkinclub.checkinclub_back.domain.personal.report.entity.ReportContent.Prescription;
import com.checkinclub.checkinclub_back.domain.personal.report.entity.ReportContent.Profile;
import com.checkinclub.checkinclub_back.infra.ollama.OllamaAIService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 초안의 문장만 AI 로 다시 쓴다. 주제 · 숫자 · 유형 이름은 건드리지 못하게 하고,
 * 빈 칸이나 실패는 초안 문장을 그대로 둔다.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ReportAiWriter {

    private final OllamaAIService ollamaAIService;
    private final ObjectMapper objectMapper;

    public ReportContent write(ReportAnalyzer.Draft draft) {
        ReportContent c = draft.content();
        try {
            JsonNode root = objectMapper.readTree(ollamaAIService.callAiJson(prompt(draft)));

            Persona p = c.persona();
            Persona persona = new Persona(p.code(), p.name(), p.tagline(), text(root, "persona", p.description()), p.traits());
            Prescription rx = c.prescription();
            Prescription prescription = new Prescription(rx.title(), text(root, "prescription", rx.detail()),
                    rx.frequency(), rx.timeSlot(), rx.focusDays());

            return new ReportContent(
                    c.enoughData(), true, c.stats(), c.dayRates(), c.timeBands(), persona,
                    text(root, "headline", c.headline()),
                    overlay(c.strengths(), root.path("strengths")),
                    overlay(c.weaknesses(), root.path("weaknesses")),
                    c.goalFits(),
                    c.fitSummary().isBlank() ? "" : text(root, "fit", c.fitSummary()),
                    prescription,
                    missions(root.path("missions"), c.missions()),
                    text(root, "closing", c.closing()),
                    c.race(),
                    profile(c.profile(), root)
            );
        } catch (Exception e) {
            log.warn("퍼스널 리포트 AI 작성 실패 — 규칙 문장 사용 | error={}", e.getMessage());
            return c;
        }
    }

    private String prompt(ReportAnalyzer.Draft draft) {
        ReportContent c = draft.content();
        boolean race = c.race() != null;
        return String.format("""
                너는 체크인클럽의 AI 감독관이야. 한 사람의 %s 퍼스널 리포트 문장을 써.
                사주 리포트처럼 "나를 꿰뚫어 본다"는 느낌이 나야 하지만, 근거는 오직 아래 [사실]이야.

                [사실]
                - %s

                [이미 정해진 항목 — 이름과 숫자는 바꾸지 마]
                - 유형: %s (%s)
                - 강점 주제: %s
                - 약점 주제: %s
                - 처방: %s / %s / 시간대 %s

                [규칙]
                - [사실]에 없는 숫자, 사건, 감정은 지어내지 마
                - "누구나 그렇다" 같은 막연한 말 금지. 이 사람의 숫자를 문장에 녹여
                - 모든 문장은 "~요"로 끝나는 완결된 문장 ("~습니다", "~다", 명사로 끝내기 금지), 이모지 금지
                - 출력 예시의 문장을 그대로 베끼지 마
                - 근거가 약한 숫자(할 일 1~2개짜리)를 단정적으로 일반화하지 마
                - strengths, weaknesses 배열 길이는 주제 개수와 같게 (주제가 없으면 빈 배열)

                [출력 — JSON 만. 아래 값은 말투 예시일 뿐, 내용은 [사실]로 새로 써]
                {
                  "headline": "화요일만 넘기면 달라질 한 주였어요 (35자 이내)",
                  "persona": "할 일 10개 중 2개를 끝냈어요. 움직인 날은 짧게 몰아서 해냈어요 (2문장, 90자 이내)",
                  "strengths": ["강점 주제 순서대로, 예: 3일 연속으로 체크인을 이어갔어요 (각 50자 이내)"],
                  "weaknesses": ["약점 주제 순서대로, 예: 화요일 할 일 9개 중 1개만 끝냈어요 (각 50자 이내)"],
                  "profile": "설문 · 캘린더 · 체크인을 겹쳐 본 이 사람 (언제 여유가 있고 어떤 경향인지, 2문장, 90자 이내)",
                  "fit": "[사실]의 목표별 달성률만 비교한 한 문장, 예: 습관형 목표에서 더 꾸준했어요 (45자 이내)",
                  "prescription": "횟수를 줄이고 오후로 시간을 모아 보세요 (60자 이내)",
                  "missions": ["다음 %s 실천 미션 3개, 예: 화요일엔 할 일 하나만 남기기 (각 25자 이내)"],
                  "closing": "이 사람의 이번 기록에만 해당하는 마무리 한 문장, ~요로 끝 (35자 이내)"
                }
                """,
                race ? "레이스 완주" : "주간",
                String.join("\n- ", draft.facts()),
                c.persona().name(), c.persona().tagline(),
                topics(c.strengths()),
                topics(c.weaknesses()),
                c.prescription().title(), c.prescription().frequency(), c.prescription().timeSlot(),
                race ? "레이스" : "주"
        );
    }

    private Profile profile(Profile p, JsonNode root) {
        if (p == null) return null;
        return new Profile(text(root, "profile", p.summary()), p.traits(), p.freeWindows(), p.busyPercent(),
                p.tendencies(), p.calendarConnected(), p.surveyDone());
    }

    private String topics(List<Insight> insights) {
        if (insights.isEmpty()) return "없음";
        return insights.stream()
                .map(i -> String.format("%s [%s]", i.title(), i.evidence()))
                .collect(Collectors.joining(" / "));
    }

    private String text(JsonNode root, String key, String fallback) {
        String v = root.path(key).asText("").trim();
        return v.isEmpty() ? fallback : v;
    }

    private List<Insight> overlay(List<Insight> base, JsonNode arr) {
        List<Insight> out = new ArrayList<>();
        for (int i = 0; i < base.size(); i++) {
            Insight b = base.get(i);
            String v = arr.isArray() && i < arr.size() ? arr.get(i).asText("").trim() : "";
            out.add(new Insight(b.title(), v.isEmpty() ? b.detail() : v, b.evidence()));
        }
        return out;
    }

    private List<String> missions(JsonNode arr, List<String> fallback) {
        if (!arr.isArray()) return fallback;
        List<String> out = new ArrayList<>();
        arr.forEach(n -> {
            String v = n.asText("").trim();
            if (!v.isEmpty()) out.add(v);
        });
        return out.size() >= 2 ? out.stream().limit(3).toList() : fallback;
    }
}
