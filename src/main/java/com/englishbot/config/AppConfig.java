package com.englishbot.config;

import com.englishbot.bot.EnglishLearningBot;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import reactor.netty.http.client.HttpClient;

@Configuration
@EnableConfigurationProperties(AppProperties.class)
@RequiredArgsConstructor
public class AppConfig {

    @Bean
    public WebClient openAiWebClient(AppProperties properties) {
        return WebClient.builder()
                .baseUrl(properties.getOpenai().getBaseUrl())
                .clientConnector(new ReactorClientHttpConnector(HttpClient.create()))
                .build();
    }

    @Bean
    public WebClient elevenLabsWebClient(AppProperties properties) {
        return WebClient.builder()
                .baseUrl(properties.getElevenlabs().getBaseUrl())
                .clientConnector(new ReactorClientHttpConnector(HttpClient.create()))
                .build();
    }

    @Bean
    public TelegramBotsApi telegramBotsApi(EnglishLearningBot bot) throws Exception {
        TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
        botsApi.registerBot(bot);
        return botsApi;
    }
}
