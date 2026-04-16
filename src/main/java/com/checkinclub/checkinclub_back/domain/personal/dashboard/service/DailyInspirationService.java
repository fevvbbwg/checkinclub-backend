package com.checkinclub.checkinclub_back.domain.personal.dashboard.service;

import com.checkinclub.checkinclub_back.domain.personal.dashboard.dto.DailyInspirationResponse;
import com.checkinclub.checkinclub_back.domain.personal.dashboard.entity.DailyInspiration;
import com.checkinclub.checkinclub_back.domain.personal.dashboard.repository.DailyInspirationRepository;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.infra.ollama.OllamaAIService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class DailyInspirationService {

    private final DailyInspirationRepository inspirationRepository;
    private final OllamaAIService ollamaAIService;
    private final WebClient webClient = WebClient.create();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional
    public DailyInspirationResponse getTodayInspiration(User user, int weekSuccessRate) {
        LocalDate today = LocalDate.now();
        Optional<DailyInspiration> existing = inspirationRepository.findTopByUserIdAndTargetDateOrderByCreatedAtDesc(user.getId(), today);

        if (existing.isPresent()) {
            DailyInspiration ins = existing.get();
            return DailyInspirationResponse.builder()
                    .quote(ins.getQuote())
                    .author(ins.getAuthor())
                    .aiAdvice(ins.getAiAdvice())
                    .build();
        }

        String quote = "Success is not final, failure is not fatal: it is the courage to continue that counts.";
        String author = "Winston Churchill";

        try {
            String response = webClient.get()
                    .uri("https://zenquotes.io/api/today")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(response);
            if (root.isArray() && !root.isEmpty()) {
                quote = root.get(0).path("q").asText();
                author = root.get(0).path("a").asText();
            }
        } catch (Exception e) {
            log.error("Failed to fetch quote from ZenQuotes", e);
        }

        int streak = user.getCurrentStreak() != null ? user.getCurrentStreak() : 0;
        String aiAdvice = ollamaAIService.generateDailyInspirationAdvice(
                quote, author, user.getNickname(), streak, weekSuccessRate
        );

        DailyInspiration newInspiration = DailyInspiration.builder()
                .user(user)
                .targetDate(today)
                .quote(quote)
                .author(author)
                .aiAdvice(aiAdvice)
                .build();

        inspirationRepository.save(newInspiration);

        return DailyInspirationResponse.builder()
                .quote(quote)
                .author(author)
                .aiAdvice(aiAdvice)
                .build();
    }
}
