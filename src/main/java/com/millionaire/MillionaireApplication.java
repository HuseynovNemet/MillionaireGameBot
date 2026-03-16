package com.millionaire;

import com.millionaire.service.MillionaireBot;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@SpringBootApplication
public class MillionaireApplication {

    public static void main(String[] args) {
        SpringApplication.run(MillionaireApplication.class, args);
    }
    @Bean
    public TelegramBotsApi telegramBotsApi(MillionaireBot millionaireBot) throws TelegramApiException {
        var api = new TelegramBotsApi(DefaultBotSession.class);
        api.registerBot(millionaireBot);
        return api;
    }
}
