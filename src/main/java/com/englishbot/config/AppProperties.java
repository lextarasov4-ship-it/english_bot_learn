package com.englishbot.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Data
@Validated
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    @NotNull
    private Telegram telegram = new Telegram();
    @NotNull
    private OpenAi openai = new OpenAi();
    @NotNull
    private ElevenLabs elevenlabs = new ElevenLabs();
    @NotNull
    private Ffmpeg ffmpeg = new Ffmpeg();
    @NotNull
    private Conversation conversation = new Conversation();

    @Data
    public static class Telegram {
        @NotBlank
        private String botToken;
        @NotBlank
        private String botUsername;
    }

    @Data
    public static class OpenAi {
        @NotBlank
        private String apiKey;
        @NotBlank
        private String baseUrl;
        @NotBlank
        private String model;
        @NotBlank
        private String whisperModel;
    }

    @Data
    public static class ElevenLabs {
        @NotBlank
        private String apiKey;
        @NotBlank
        private String baseUrl;
        @NotBlank
        private String voiceId;
    }

    @Data
    public static class Ffmpeg {
        @NotBlank
        private String binaryPath;
        private int timeoutSeconds = 30;
    }

    @Data
    public static class Conversation {
        private int historySize = 10;
        private int maxVoiceSeconds = 60;
    }
}
