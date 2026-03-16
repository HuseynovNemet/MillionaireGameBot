package com.millionaire.service;

import com.millionaire.dto.GameResponse;
import com.millionaire.dto.QuestionDTO;
import com.millionaire.dto.AnswerRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.ArrayList;
import java.util.List;

@Component
public class MillionaireBot extends TelegramLongPollingBot {

    private final GameService gameService;

    @Value("${telegram.bot.token}")
    private String botToken;

    @Value("${telegram.bot.username}")
    private String botUsername;

    // Sessiya ID-sini müvəqqəti saxlamaq üçün (Real layihədə bunu bazadan chatId ilə tapmalısan)
    private Long currentSessionId;

    public MillionaireBot(GameService gameService) {
        this.gameService = gameService;
    }

    @Override
    public String getBotUsername() { return botUsername; }

    @Override
    public String getBotToken() { return botToken; }

    @Override
    public void onUpdateReceived(Update update) {
        // 1. Yazılı mesaj gələndə (/start üçün)
        if (update.hasMessage() && update.getMessage().hasText()) {
            handleTextMessage(update);
        }
        // 2. Düyməyə (Inline Button) basanda
        else if (update.hasCallbackQuery()) {
            handleCallbackQuery(update);
        }
    }

    private void handleTextMessage(Update update) {
        String messageText = update.getMessage().getText();
        long chatId = update.getMessage().getChatId();
        String firstName = update.getMessage().getFrom().getFirstName();

        if (messageText.equals("/start")) {
            GameResponse response = gameService.startNewGame(chatId, firstName);
            this.currentSessionId = response.getSessionId(); // Sessiyanı yadda saxla

            sendQuestion(chatId, "Xoş gəldin, " + firstName + "!\n\n", response);
        }
    }

    private void handleCallbackQuery(Update update) {
        String callbackData = update.getCallbackQuery().getData(); // Məsələn: "answer_A"
        long chatId = update.getCallbackQuery().getMessage().getChatId();
        String selectedOption = callbackData.split("_")[1]; // "A" hissəsini götürür

        AnswerRequest request = new AnswerRequest();
        request.setSessionId(currentSessionId);
        request.setSelectedOption(selectedOption);

        GameResponse response = gameService.checkAnswer(request);

        if (response.isGameOver()) {
            sendText(chatId, "Oyun bitdi! Səhv cavab verdiniz. Qazancınız: " + response.getTotalWinAmount() + " AZN");
        } else {
            sendQuestion(chatId, "Düzdür! Növbəti sual gəlir:\n\n", response);
        }
    }

    private void sendQuestion(long chatId, String prefix, GameResponse response) {
        QuestionDTO q = response.getQuestion();
        String text = prefix + "Səviyyə " + response.getCurrentLevel() + ": " + q.getContent();

        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId));
        message.setText(text);
        message.setReplyMarkup(createButtons(q));

        try {
            execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    private InlineKeyboardMarkup createButtons(QuestionDTO q) {
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        // Variantlar: A, B bir sətirdə; C, D bir sətirdə
        rows.add(List.of(createBtn("A: " + q.getOptionA(), "answer_A"), createBtn("B: " + q.getOptionB(), "answer_B")));
        rows.add(List.of(createBtn("C: " + q.getOptionC(), "answer_C"), createBtn("D: " + q.getOptionD(), "answer_D")));

        markup.setKeyboard(rows);
        return markup;
    }

    private InlineKeyboardButton createBtn(String text, String callbackData) {
        InlineKeyboardButton btn = new InlineKeyboardButton();
        btn.setText(text);
        btn.setCallbackData(callbackData);
        return btn;
    }

    private void sendText(long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId));
        message.setText(text);
        try { execute(message); } catch (TelegramApiException e) { e.printStackTrace(); }
    }
}