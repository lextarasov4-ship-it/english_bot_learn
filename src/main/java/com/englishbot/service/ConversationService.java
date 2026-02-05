package com.englishbot.service;

import com.englishbot.config.AppProperties;
import com.englishbot.persistence.ContentType;
import com.englishbot.persistence.ConversationMessage;
import com.englishbot.persistence.ConversationMessageRepository;
import com.englishbot.persistence.Direction;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ConversationService {
    private final ConversationMessageRepository messageRepository;
    private final AppProperties properties;

    public void saveUserMessage(Long telegramUserId, String text, ContentType contentType) {
        saveMessage(telegramUserId, Direction.USER, text, contentType);
    }

    public void saveBotMessage(Long telegramUserId, String text, ContentType contentType) {
        saveMessage(telegramUserId, Direction.BOT, text, contentType);
    }

    private void saveMessage(Long telegramUserId, Direction direction, String text, ContentType contentType) {
        ConversationMessage message = new ConversationMessage();
        message.setTelegramUserId(telegramUserId);
        message.setDirection(direction);
        message.setContentType(contentType);
        message.setTextContent(text);
        messageRepository.save(message);
    }

    public List<ConversationMessage> getRecentMessages(Long telegramUserId) {
        int size = properties.getConversation().getHistorySize();
        List<ConversationMessage> messages = messageRepository.findByTelegramUserIdOrderByCreatedAtDesc(
                telegramUserId,
                PageRequest.of(0, size)
        );
        Collections.reverse(messages);
        return messages;
    }

    public void resetConversation(Long telegramUserId) {
        messageRepository.deleteByTelegramUserId(telegramUserId);
    }
}
