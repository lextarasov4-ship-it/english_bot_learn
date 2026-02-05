package com.englishbot.bot;

import com.englishbot.config.AppProperties;
import com.englishbot.dto.LlmResponse;
import com.englishbot.persistence.ContentType;
import com.englishbot.persistence.Mode;
import com.englishbot.persistence.UserProfile;
import com.englishbot.service.AudioService;
import com.englishbot.service.ConversationService;
import com.englishbot.service.LlmService;
import com.englishbot.service.SttService;
import com.englishbot.service.TtsService;
import com.englishbot.service.UserProfileService;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.GetFile;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendVoice;
import org.telegram.telegrambots.meta.api.objects.Audio;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.Voice;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Component
@RequiredArgsConstructor
@Slf4j
public class EnglishLearningBot extends TelegramLongPollingBot {
    private final AppProperties properties;
    private final UserProfileService userProfileService;
    private final ConversationService conversationService;
    private final LlmService llmService;
    private final SttService sttService;
    private final TtsService ttsService;
    private final AudioService audioService;

    @Override
    public String getBotUsername() {
        return properties.getTelegram().getBotUsername();
    }

    @Override
    public String getBotToken() {
        return properties.getTelegram().getBotToken();
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage()) {
            Message message = update.getMessage();
            if (message.hasText()) {
                handleText(message);
            } else if (message.hasVoice()) {
                handleVoice(message, message.getVoice());
            } else if (message.hasAudio()) {
                handleAudio(message, message.getAudio());
            }
        }
    }

    private void handleText(Message message) {
        String text = message.getText();
        Long userId = message.getFrom().getId();
        UserProfile profile = userProfileService.getOrCreate(userId);

        if (text.startsWith("/")) {
            handleCommand(message, profile, text);
            return;
        }

        var history = conversationService.getRecentMessages(userId);
        conversationService.saveUserMessage(userId, text, ContentType.TEXT);
        LlmResponse response = llmService.generateResponse(profile, history, text);
        String formatted = formatForMode(profile, response, false, null);
        conversationService.saveBotMessage(userId, formatted, ContentType.TEXT);
        sendText(message.getChatId(), formatted);
    }

    private void handleCommand(Message message, UserProfile profile, String commandText) {
        String[] parts = commandText.trim().split("\\s+", 2);
        String command = parts[0].toLowerCase(Locale.ROOT);
        String arg = parts.length > 1 ? parts[1].trim() : "";
        switch (command) {
            case "/start" -> {
                sendText(message.getChatId(), "Welcome! Choose your level (A1-C2), language (ru/en), mode (chat/teacher/roleplay), goal (travel/work/exam/general), and topic. Use /level, /language, /mode, /goal, /topic. Use /reset to clear history.");
                userProfileService.save(profile);
            }
            case "/level" -> updateLevel(message, profile, arg);
            case "/language" -> updateLanguage(message, profile, arg);
            case "/mode" -> updateMode(message, profile, arg);
            case "/goal" -> updateGoal(message, profile, arg);
            case "/topic" -> updateTopic(message, profile, arg);
            case "/reset" -> {
                conversationService.resetConversation(profile.getTelegramUserId());
                sendText(message.getChatId(), "Session reset. Let's start fresh!");
            }
            default -> sendText(message.getChatId(), "Unknown command. Try /level, /mode, /goal, /topic, /reset.");
        }
    }

    private void updateLevel(Message message, UserProfile profile, String arg) {
        try {
            profile.setLevel(Enum.valueOf(com.englishbot.persistence.Level.class, arg.toUpperCase(Locale.ROOT)));
            userProfileService.save(profile);
            sendText(message.getChatId(), "Level updated to " + profile.getLevel());
        } catch (IllegalArgumentException ex) {
            sendText(message.getChatId(), "Invalid level. Use A1, A2, B1, B2, C1, C2.");
        }
    }

    private void updateMode(Message message, UserProfile profile, String arg) {
        try {
            profile.setMode(Enum.valueOf(Mode.class, arg.toUpperCase(Locale.ROOT)));
            userProfileService.save(profile);
            sendText(message.getChatId(), "Mode updated to " + profile.getMode());
        } catch (IllegalArgumentException ex) {
            sendText(message.getChatId(), "Invalid mode. Use chat, teacher, or roleplay.");
        }
    }

    private void updateLanguage(Message message, UserProfile profile, String arg) {
        try {
            profile.setExplanationLanguage(Enum.valueOf(com.englishbot.persistence.ExplanationLanguage.class, arg.toUpperCase(Locale.ROOT)));
            userProfileService.save(profile);
            sendText(message.getChatId(), "Explanation language updated to " + profile.getExplanationLanguage());
        } catch (IllegalArgumentException ex) {
            sendText(message.getChatId(), "Invalid language. Use ru or en.");
        }
    }

    private void updateGoal(Message message, UserProfile profile, String arg) {
        try {
            profile.setGoal(Enum.valueOf(com.englishbot.persistence.Goal.class, arg.toUpperCase(Locale.ROOT)));
            userProfileService.save(profile);
            sendText(message.getChatId(), "Goal updated to " + profile.getGoal());
        } catch (IllegalArgumentException ex) {
            sendText(message.getChatId(), "Invalid goal. Use travel, work, exam, general.");
        }
    }

    private void updateTopic(Message message, UserProfile profile, String arg) {
        if (arg.isBlank()) {
            sendText(message.getChatId(), "Please provide a topic after /topic.");
            return;
        }
        profile.setTopic(arg);
        userProfileService.save(profile);
        sendText(message.getChatId(), "Topic updated to " + arg);
    }

    private void handleVoice(Message message, Voice voice) {
        if (voice.getDuration() != null && voice.getDuration() > properties.getConversation().getMaxVoiceSeconds()) {
            sendText(message.getChatId(), "Voice message too long. Please keep it under " + properties.getConversation().getMaxVoiceSeconds() + " seconds.");
            return;
        }
        processVoiceMessage(message, voice.getFileId(), "voice.ogg");
    }

    private void handleAudio(Message message, Audio audio) {
        if (audio.getDuration() != null && audio.getDuration() > properties.getConversation().getMaxVoiceSeconds()) {
            sendText(message.getChatId(), "Audio too long. Please keep it under " + properties.getConversation().getMaxVoiceSeconds() + " seconds.");
            return;
        }
        processVoiceMessage(message, audio.getFileId(), "audio.mp3");
    }

    private void processVoiceMessage(Message message, String fileId, String fileName) {
        Long userId = message.getFrom().getId();
        UserProfile profile = userProfileService.getOrCreate(userId);
        Path oggFile = null;
        Path wavFile = null;
        Path ttsMp3 = null;
        Path ttsOgg = null;
        try {
            oggFile = Files.createTempFile("telegram", fileName);
            org.telegram.telegrambots.meta.api.objects.File telegramFile = execute(new GetFile(fileId));
            downloadFile(telegramFile, oggFile.toFile());

            wavFile = audioService.convertOggToWav(oggFile);
            String transcript = sttService.transcribe(wavFile);
            var history = conversationService.getRecentMessages(userId);
            conversationService.saveUserMessage(userId, transcript, ContentType.VOICE);

            LlmResponse response = llmService.generateResponse(profile, history, transcript);
            String formattedText = formatForMode(profile, response, true, transcript);
            conversationService.saveBotMessage(userId, formattedText, ContentType.VOICE);

            byte[] ttsBytes = ttsService.synthesize(response.getAnswer());
            ttsMp3 = Files.createTempFile("tts", ".mp3");
            Files.write(ttsMp3, ttsBytes);
            ttsOgg = audioService.convertToOpus(ttsMp3);

            sendVoice(message.getChatId(), ttsOgg.toFile());
            sendText(message.getChatId(), formattedText);
        } catch (Exception ex) {
            log.error("Failed to process voice message", ex);
            sendText(message.getChatId(), "Sorry, I couldn't process your voice message. Please try again or send text.");
        } finally {
            audioService.safeDelete(oggFile);
            audioService.safeDelete(wavFile);
            audioService.safeDelete(ttsMp3);
            audioService.safeDelete(ttsOgg);
        }
    }

    private void sendText(Long chatId, String text) {
        SendMessage message = new SendMessage(String.valueOf(chatId), text);
        try {
            execute(message);
        } catch (TelegramApiException ex) {
            log.error("Failed to send message", ex);
        }
    }

    private void sendVoice(Long chatId, File audioFile) {
        SendVoice sendVoice = new SendVoice();
        sendVoice.setChatId(String.valueOf(chatId));
        sendVoice.setVoice(new InputFile(audioFile));
        try {
            execute(sendVoice);
        } catch (TelegramApiException ex) {
            log.error("Failed to send voice message", ex);
        }
    }

    private String formatForMode(UserProfile profile, LlmResponse response, boolean includeTranscript, String transcript) {
        if (profile.getMode() == Mode.TEACHER) {
            return response.formatForUser(includeTranscript, transcript);
        }
        StringBuilder builder = new StringBuilder();
        if (includeTranscript && transcript != null && !transcript.isBlank()) {
            builder.append("Transcript: ").append(transcript).append("\n\n");
        }
        builder.append(response.getAnswer());
        if (profile.getMode() == Mode.CHAT && response.getCorrections() != null && !response.getCorrections().isEmpty()) {
            builder.append("\n\nHints:\n");
            for (String correction : response.getCorrections()) {
                builder.append("- ").append(correction).append("\n");
            }
        }
        if (profile.getMode() == Mode.ROLEPLAY && response.getExercise() != null && !response.getExercise().isBlank()) {
            builder.append("\n\nNext: ").append(response.getExercise());
        }
        return builder.toString().trim();
    }
}
