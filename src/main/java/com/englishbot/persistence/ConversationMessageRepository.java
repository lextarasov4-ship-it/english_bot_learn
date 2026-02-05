package com.englishbot.persistence;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConversationMessageRepository extends JpaRepository<ConversationMessage, Long> {
    List<ConversationMessage> findByTelegramUserIdOrderByCreatedAtDesc(Long telegramUserId, Pageable pageable);

    void deleteByTelegramUserId(Long telegramUserId);
}
