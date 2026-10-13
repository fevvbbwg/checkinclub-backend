package com.checkinclub.checkinclub_back.infra.ai.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Groq Chat Completions 호출부. 대화형 응답(AiService)과 JSON 작업(OllamaAIService)이 함께 쓴다.
 */
@Component
@Slf4j
public class GroqClient {

    // 무료 티어는 분당 출력 토큰이 1000개라 이보다 크게 잡으면 요청 자체가 거절된다.
    private static final int MAX_TOKENS = 1024;

    @Value("${groq.api.key}")
    private String apiKey;
    @Value("${groq.api.url}")
    private String apiUrl;
    @Value("${groq.api.model}")
    private String model;

    private final WebClient webClient = WebClient.create();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String chat(String prompt, double temperature) throws Exception {
        return send(prompt, temperature, false);
    }

    public String chatJson(String prompt, double temperature) throws Exception {
        return send(prompt, temperature, true);
    }

    private String send(String prompt, double temperature, boolean jsonMode) throws Exception {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("messages", List.of(Map.of("role", "user", "content", prompt)));
        requestBody.put("temperature", temperature);
        requestBody.put("max_tokens", MAX_TOKENS);
        if (jsonMode) {
            requestBody.put("response_format", Map.of("type", "json_object"));
        }

        String response = webClient.post()
                .uri(apiUrl)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(20))
                .block();

        JsonNode root = objectMapper.readTree(response);
        if (root.has("error")) {
            throw new IllegalStateException(root.path("error").path("message").asText());
        }

        JsonNode choice = root.path("choices").path(0);
        // 잘린 JSON은 파싱이 안 되므로 실패로 본다
        if (jsonMode && "length".equals(choice.path("finish_reason").asText())) {
            throw new IllegalStateException("응답이 max_tokens에서 잘림");
        }

        String text = choice.path("message").path("content").asText();
        if (text.isBlank()) {
            throw new IllegalStateException("빈 응답");
        }
        return clean(text);
    }

    // 추론형 모델이 붙이는 <think> 블록과 코드펜스를 제거한다.
    private String clean(String text) {
        return text.replaceAll("(?s)<think>.*?</think>", "")
                .replaceAll("```[a-zA-Z]*", "")
                .replaceAll("```", "")
                .trim();
    }
}
