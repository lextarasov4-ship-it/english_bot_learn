package com.englishbot.dto;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class LlmResponse {
    private String answer;
    private List<String> corrections = new ArrayList<>();
    private String betterVersion;
    private String exercise;

    public String formatForUser(boolean includeTranscript, String transcript) {
        StringBuilder builder = new StringBuilder();
        if (includeTranscript && transcript != null && !transcript.isBlank()) {
            builder.append("Transcript: ").append(transcript).append("\n\n");
        }
        if (answer != null && !answer.isBlank()) {
            builder.append("Answer: ").append(answer).append("\n\n");
        }
        if (corrections != null && !corrections.isEmpty()) {
            builder.append("Corrections:\n");
            for (int i = 0; i < corrections.size(); i++) {
                builder.append(i + 1).append(") ").append(corrections.get(i)).append("\n");
            }
            builder.append("\n");
        }
        if (betterVersion != null && !betterVersion.isBlank()) {
            builder.append("Better version: ").append(betterVersion).append("\n\n");
        }
        if (exercise != null && !exercise.isBlank()) {
            builder.append("Exercise: ").append(exercise).append("\n");
        }
        return builder.toString().trim();
    }
}
