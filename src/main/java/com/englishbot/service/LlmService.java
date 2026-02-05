package com.englishbot.service;

import com.englishbot.config.AppProperties;
import com.englishbot.dto.LlmResponse;
import com.englishbot.persistence.ConversationMessage;
import com.englishbot.persistence.Direction;
import com.englishbot.persistence.UserProfile;
import com.englishbot.util.PromptBuilder;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
@Slf4j
public class LlmService {
    private final WebClient openAiWebClient;
    private final AppProperties properties;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final PromptBuilder promptBuilder = new PromptBuilder();

    public LlmResponse generateResponse(UserProfile profile, List<ConversationMessage> history, String userInput) {
        Map<String, Object> body = new HashMap<>();
        body.put("model", properties.getOpenai().getModel());
        body.put("input", buildInput(profile, history, userInput));

        String responseText = executeWithRetry(body);
        return parseLlmResponse(responseText);
    }

    private List<Map<String, Object>> buildInput(UserProfile profile, List<ConversationMessage> history, String userInput) {
        List<Map<String, Object>> input = new ArrayList<>();
        input.add(message("system", promptBuilder.buildSystemPrompt(profile)));
        if (history != null) {
            for (ConversationMessage message : history) {
                String role = message.getDirection() == Direction.USER ? "user" : "assistant";
                input.add(message(role, message.getTextContent()));
            }
        }
        input.add(message("user", promptBuilder.buildUserMessage(userInput)));
        return input;
    }

    private Map<String, Object> message(String role, String text) {
        Map<String, Object> message = new HashMap<>();
        message.put("role", role);
        List<Map<String, String>> content = new ArrayList<>();
        content.add(Map.of("type", "text", "text", text));
        message.put("content", content);
        return message;
    }

    private String executeWithRetry(Map<String, Object> body) {
        int attempts = 0;
        RuntimeException lastException = null;
        while (attempts < 2) {
            attempts++;
            try {
                return openAiWebClient.post()
                        .uri("/responses")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getOpenai().getApiKey())
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(body)
                        .retrieve()
                        .bodyToMono(String.class)
                        .timeout(Duration.ofSeconds(40))
                        .block();
            } catch (RuntimeException ex) {
                lastException = ex;
                log.warn("OpenAI request failed attempt {}", attempts, ex);
                try {
                    Thread.sleep(500L * attempts);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        throw lastException != null ? lastException : new IllegalStateException("OpenAI request failed");
    }

    private LlmResponse parseLlmResponse(String responseText) {
        if (responseText == null) {
            LlmResponse fallback = new LlmResponse();
            fallback.setAnswer("Sorry, I could not generate a response.");
            return fallback;
        }
        String output = extractOutputText(responseText);
        if (output == null || output.isBlank()) {
            LlmResponse fallback = new LlmResponse();
            fallback.setAnswer(responseText);
            return fallback;
        }
        try {
            return objectMapper.readValue(output, LlmResponse.class);
        } catch (JsonProcessingException ex) {
            log.warn("Failed to parse LLM JSON, falling back to plain text", ex);
            LlmResponse fallback = new LlmResponse();
            fallback.setAnswer(output);
            return fallback;
        }
    }

    private String extractOutputText(String rawResponse) {
        try {
            JsonNode root = objectMapper.readTree(rawResponse);
            JsonNode outputTextNode = root.at("/output_text");
            if (!outputTextNode.isMissingNode()) {
                return outputTextNode.asText();
            }
            JsonNode output = root.path("output");
            if (output.isArray() && !output.isEmpty()) {
                JsonNode content = output.get(0).path("content");
                if (content.isArray() && !content.isEmpty()) {
                    return content.get(0).path("text").asText();
                }
            }
        } catch (JsonProcessingException ex) {
            log.warn("Unable to parse OpenAI response as JSON", ex);
        }
        return rawResponse;
    }
}
