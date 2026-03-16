package com.millionaire.service;
import com.millionaire.dao.entity.GameSession;
import com.millionaire.dao.entity.Player;
import com.millionaire.dao.entity.Question;
import com.millionaire.dao.repository.GameSessionRepository;
import com.millionaire.dao.repository.PlayerRepository;
import com.millionaire.dao.repository.QuestionRepository;
import com.millionaire.dto.AnswerRequest;
import com.millionaire.dto.GameResponse;
import lombok.RequiredArgsConstructor;
import com.millionaire.mapper.GameMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GameService {

    private final PlayerRepository playerRepository;
    private final QuestionRepository questionRepository;
    private final GameSessionRepository sessionRepository;
    private final GameMapper gameMapper;
    private final JokerService jokerService;


    // 1. Yeni Oyuna Başla
    @Transactional
    public GameResponse startNewGame(Long chatId, String username) {
        // Oyunçunu tap və ya yarat
        Player player = playerRepository.findByTelegramChatId(chatId)
                .orElseGet(() -> {
                    Player newPlayer = new Player();
                    newPlayer.setTelegramChatId(chatId);
                    newPlayer.setUsername(username);
                    return playerRepository.save(newPlayer);
                });

        // Varsa, köhnə aktiv oyunu bağla
        sessionRepository.findByPlayerAndIsGameOverFalse(player)
                .ifPresent(s -> {
                    s.setIsGameOver(true);
                    sessionRepository.save(s);
                });

        // Yeni sessiya yarat
        GameSession session = new GameSession();
        session.setPlayer(player);
        session.setCurrentLevel(1);
        session.setIsGameOver(false);
        session.setTotalWinAmount(0L);
        session.setStartTime(LocalDate.now());

        // İlk sualı gətir
        Question firstQuestion = questionRepository.findRandomQuestionByLevel(1)
                .orElseThrow(() -> new RuntimeException("Sual tapılmadı!"));
        
        session.setCurrentQuestionId(firstQuestion.getId());
        GameSession savedSession = sessionRepository.save(session);

        return gameMapper.toGameResponse(savedSession, firstQuestion, "Oyun başladı! Uğurlar!");
    }

    // 2. Cavabı Yoxla
    @Transactional
    public GameResponse checkAnswer(AnswerRequest request) {
        GameSession session = sessionRepository.findById(request.getSessionId())
                .orElseThrow(() -> new RuntimeException("Sessiya tapılmadı!"));

        if (session.getIsGameOver()) {
            return gameMapper.toGameResponse(session, null, "Bu oyun artıq bitib.");
        }

        Question currentQuestion = questionRepository.findById(session.getCurrentQuestionId())
                .orElseThrow(() -> new RuntimeException("Sual tapılmadı!"));

        // Cavab düzdürsə
        if (currentQuestion.getCorrectAnswer().equalsIgnoreCase(request.getSelectedOption())) {
            
            if (session.getCurrentLevel() == 15) {
                return finishGame(session, true, "Təbriklər! Siz Milyonersiniz!");
            }

            // Növbəti səviyyəyə keç
            session.setCurrentLevel(session.getCurrentLevel() + 1);
            session.setTotalWinAmount(calculatePrize(session.getCurrentLevel() - 1));
            
            Question nextQuestion = questionRepository.findRandomQuestionByLevel(session.getCurrentLevel())
                    .orElseThrow(() -> new RuntimeException("Növbəti sual tapılmadı!"));
            
            session.setCurrentQuestionId(nextQuestion.getId());
            sessionRepository.save(session);

            return gameMapper.toGameResponse(session, nextQuestion, "Düzgün cavab! Növbəti sual gəlir.");
        } else {
            // Cavab səhvdirsə
            return finishGame(session, false, "Təəssüf, cavab səhvdir. Oyun bitdi.");
        }
    }

    // 3. Oyunu Bitirmək üçün Köməkçi Metod
    private GameResponse finishGame(GameSession session, boolean isWin, String message) {
        session.setIsGameOver(true);
        session.setEndTime(LocalDate.now());
        
        if (!isWin) {
            session.setTotalWinAmount(calculateGuaranteedPrize(session.getCurrentLevel()));
        }

        // Oyunçunun rekordunu yenilə
        Player player = session.getPlayer();
        player.setTotalGamesPlayed(player.getTotalGamesPlayed() + 1);
        if (session.getTotalWinAmount() > player.getHighScore()) {
            player.setHighScore(session.getTotalWinAmount());
        }
        playerRepository.save(player);
        sessionRepository.save(session);

        return gameMapper.toGameResponse(session, null, message);
    }

    // 4. Mükafat Hesablama (Sadə məntiq)
    private Long calculatePrize(Integer level) {
        long[] prizes = {0, 100, 200, 300, 500, 1000, 2000, 4000, 8000, 16000, 32000, 64000, 125000, 250000, 500000, 1000000};
        return prizes[level];
    }

    // Yananda qalan "yanmayan" məbləğ (5 və 10-cu suallar)
    private Long calculateGuaranteedPrize(Integer currentLevel) {
        if (currentLevel > 10) return 32000L;
        if (currentLevel > 5) return 1000L;
        return 0L;
    }

    public String useAudienceHelp(Long sessionId) {
        return jokerService.useAudienceHelp(sessionId);
    }

    public List<String> useFiftyFifty(Long sessionId) {
        return jokerService.useFiftyFifty(sessionId);
    }
}