package com.englishbot.service;

import com.englishbot.config.AppProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
@Slf4j
public class SttService {
    private final WebClient openAiWebClient;
    private final AppProperties properties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String transcribe(Path wavFile) throws IOException {
        MultipartBodyBuilder bodyBuilder = new MultipartBodyBuilder();
        bodyBuilder.part("file", new FileSystemResource(wavFile.toFile()))
                .contentType(MediaType.APPLICATION_OCTET_STREAM);
        bodyBuilder.part("model", properties.getOpenai().getWhisperModel());
        String response = executeWithRetry(bodyBuilder);
        return parseText(response);
    }

    private String executeWithRetry(MultipartBodyBuilder bodyBuilder) throws IOException {
        int attempts = 0;
        RuntimeException lastException = null;
        while (attempts < 2) {
            attempts++;
            try {
                return openAiWebClient.post()
                        .uri("/audio/transcriptions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getOpenai().getApiKey())
                        .contentType(MediaType.MULTIPART_FORM_DATA)
                        .body(BodyInserters.fromMultipartData(bodyBuilder.build()))
                        .retrieve()
                        .bodyToMono(String.class)
                        .timeout(Duration.ofSeconds(60))
                        .block();
            } catch (RuntimeException ex) {
                lastException = ex;
                log.warn("Whisper request failed attempt {}", attempts, ex);
                try {
                    Thread.sleep(500L * attempts);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        if (lastException != null) {
            throw lastException;
        }
        throw new IOException("Whisper request failed");
    }

    private String parseText(String response) throws IOException {
        if (response == null) {
            return "";
        }
        JsonNode root = objectMapper.readTree(response);
        JsonNode textNode = root.path("text");
        return textNode.asText("");
    }
}
