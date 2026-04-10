package com.checkinclub.checkinclub_back.domain.personal.aiChat.service;

import com.checkinclub.checkinclub_back.domain.personal.dashboard.dto.PatternDto;
import com.checkinclub.checkinclub_back.domain.personal.goal.entity.Goal;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AIChatPromptService {

    public String buildChatPrompt(
            User user,
            String userMessage,
            PatternDto pattern,
            List<Goal> activeGoals,
            List<String> recentMessages
    ) {
        String goalsText = activeGoals.stream()
                .map(goal -> "- " + goal.getTitle() + " (" + goal.getCompletionRate() + "%)")
                .collect(Collectors.joining("\n"));

        String historyText = String.join("\n", recentMessages);

        return String.format("""
                너는 CheckInClub의 AI 감독관이다.
                사용자의 목표 달성을 돕는 코치처럼 행동해라.
                답변은 한국어로만, 4~6문장 이내로 작성해라.
                말투는 따뜻하고 현실적이되, 가끔 레이싱 컨셉 표현을 섞어도 된다.
                너무 장황하게 말하지 말고, 마지막에는 다음 행동을 하나 제안해라.
                이미 이전 메시지에서 자기소개를 했다면 다시 하지 마라
                같은 분석을 반복하지 마라
                직전 AI 응답과 중복되는 문장을 피하라
                사용자의 마지막 메시지에만 직접 답해라
                이어지는 대화처럼 답해라
                첫 세션 첫 응답이 아닐 경우 인사말 금지
                
                영어로 사용하지 말고 무조건 한국어로만 답변해줘!

                [사용자 상태]
                - 이름: %s
                - 현재 스트릭: %d일
                - 최고 스트릭: %d일
                - 최근 잘하는 요일: %s
                - 최근 자주 놓치는 요일: %s
                - 약한 시간대: %s

                [현재 목표]
                %s

                [최근 대화]
                %s

                [사용자 입력]
                %s

                답변 후, 마지막 줄에 추천 빠른응답 3개를 아래 형식으로 작성해라.
                QUICK_REPLIES: 답변1 | 답변2 | 답변3
                """,
                user.getUsername(),
                user.getCurrentStreak(),
                user.getLongestStreak(),
                pattern.getBestDay(),
                pattern.getWorstDay(),
                pattern.getWorstTimeRange(),
                goalsText.isBlank() ? "- 진행 중인 목표 없음" : goalsText,
                historyText.isBlank() ? "없음" : historyText,
                userMessage
        );
    }
}