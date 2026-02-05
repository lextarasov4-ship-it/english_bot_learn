package com.englishbot.util;

import com.englishbot.persistence.ExplanationLanguage;
import com.englishbot.persistence.Goal;
import com.englishbot.persistence.Level;
import com.englishbot.persistence.Mode;
import com.englishbot.persistence.UserProfile;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PromptBuilderTest {

    @Test
    void buildsSystemPromptWithProfileData() {
        UserProfile profile = new UserProfile();
        profile.setLevel(Level.B2);
        profile.setGoal(Goal.WORK);
        profile.setExplanationLanguage(ExplanationLanguage.EN);
        profile.setMode(Mode.ROLEPLAY);
        profile.setTopic("interview");

        PromptBuilder builder = new PromptBuilder();
        String prompt = builder.buildSystemPrompt(profile);

        assertThat(prompt).contains("B2");
        assertThat(prompt).contains("WORK");
        assertThat(prompt).contains("English");
        assertThat(prompt).contains("interview");
        assertThat(prompt).contains("Roleplay");
    }
}
