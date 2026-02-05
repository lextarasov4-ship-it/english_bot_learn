package com.englishbot.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "user_profiles")
@Getter
@Setter
public class UserProfile {
    @Id
    @Column(name = "telegram_user_id", nullable = false, unique = true)
    private Long telegramUserId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Level level = Level.A2;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Mode mode = Mode.TEACHER;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Goal goal = Goal.GENERAL;

    @Enumerated(EnumType.STRING)
    @Column(name = "explanation_language", nullable = false)
    private ExplanationLanguage explanationLanguage = ExplanationLanguage.RU;

    @Column(name = "topic")
    private String topic;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }
}
