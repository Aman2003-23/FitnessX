package com.fitness.AiService.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class GeminiService {

    private final WebClient webClient;

    @Value("${gemini.api.url}")
    private String geminiApiUrl;

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    public GeminiService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    public String getAnswer(String question) {
        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", question)
                        ))
                )
        );

        try {
            String url=geminiApiUrl.trim();
            log.info("calling gemini api url at: " + geminiApiUrl);
            log.info("request body: " + new ObjectMapper().writeValueAsString(requestBody));
            return webClient.post()
                    .uri(url) // ensure no trailing spaces
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", geminiApiKey)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(40))
                    .onErrorReturn("{\"error\":\"Gemini API call failed\"}") // fallback
                    .block();
        } catch (Exception e) {
            log.error("Gemini API call failed", e);
            return "{\"error\":\"Gemini API call failed\"}";
        }


}

}

