package com.englishbot.service;

import com.englishbot.config.AppProperties;
import java.time.Duration;
import java.util.HashMap;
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
public class TtsService {
    private final WebClient elevenLabsWebClient;
    private final AppProperties properties;

    public byte[] synthesize(String text) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("text", text);
        payload.put("model_id", "eleven_multilingual_v2");
        payload.put("voice_settings", Map.of("stability", 0.5, "similarity_boost", 0.7));

        return executeWithRetry(payload);
    }

    private byte[] executeWithRetry(Map<String, Object> payload) {
        int attempts = 0;
        RuntimeException lastException = null;
        while (attempts < 2) {
            attempts++;
            try {
                return elevenLabsWebClient.post()
                        .uri("/text-to-speech/{voiceId}", properties.getElevenlabs().getVoiceId())
                        .header("xi-api-key", properties.getElevenlabs().getApiKey())
                        .header(HttpHeaders.ACCEPT, "audio/mpeg")
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(payload)
                        .retrieve()
                        .bodyToMono(byte[].class)
                        .timeout(Duration.ofSeconds(40))
                        .block();
            } catch (RuntimeException ex) {
                lastException = ex;
                log.warn("ElevenLabs request failed attempt {}", attempts, ex);
                try {
                    Thread.sleep(500L * attempts);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        throw lastException != null ? lastException : new IllegalStateException("ElevenLabs request failed");
    }
}
