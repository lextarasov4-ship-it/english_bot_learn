package com.englishbot.util;

import com.englishbot.persistence.ExplanationLanguage;
import com.englishbot.persistence.Goal;
import com.englishbot.persistence.Level;
import com.englishbot.persistence.Mode;
import com.englishbot.persistence.UserProfile;
import java.util.Locale;

public class PromptBuilder {
    public String buildSystemPrompt(UserProfile profile) {
        String language = profile.getExplanationLanguage() == ExplanationLanguage.RU ? "Russian" : "English";
        String topic = profile.getTopic() != null ? profile.getTopic() : "general";
        String modeInstructions = resolveMode(profile.getMode());
        return String.format(Locale.ROOT, """
                You are a professional English tutor. Reply using the following format strictly as JSON with fields: answer, corrections, betterVersion, exercise.
                Student level: %s. Goal: %s. Explanation language: %s. Topic focus: %s.
                Mode rules: %s
                Corrections: provide 1-3 concise points when needed, otherwise empty array.
                Better version: provide if a rewrite is helpful, otherwise empty string.
                Exercise: one short task or question.
                """,
                profile.getLevel(),
                profile.getGoal(),
                language,
                topic,
                modeInstructions
        ).trim();
    }

    private String resolveMode(Mode mode) {
        if (mode == null) {
            return "Default to teacher mode.";
        }
        return switch (mode) {
            case CHAT -> "Casual conversation in English. Provide brief correction hints only for major mistakes.";
            case ROLEPLAY -> "Roleplay scenario (airport/hotel/interview). Ask questions and keep the roleplay going.";
            case TEACHER -> "Teacher mode. Follow the teacher format and provide corrections, better version, exercise.";
        };
    }

    public String buildUserMessage(String userInput) {
        return userInput == null ? "" : userInput.trim();
    }

    public static UserProfile defaults(Long telegramUserId) {
        UserProfile profile = new UserProfile();
        profile.setTelegramUserId(telegramUserId);
        profile.setLevel(Level.A2);
        profile.setMode(Mode.TEACHER);
        profile.setGoal(Goal.GENERAL);
        profile.setExplanationLanguage(ExplanationLanguage.RU);
        return profile;
    }
}
