package com.millionaire.service;

import com.millionaire.dao.entity.GameSession;
import com.millionaire.dao.entity.Question;
import com.millionaire.dao.repository.GameSessionRepository;
import com.millionaire.dao.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class JokerService {

    private final GameSessionRepository sessionRepository;
    private final QuestionRepository questionRepository;
    private final Random random = new Random();

    // 1. 50/50 Jokeri
    @Transactional
    public List<String> useFiftyFifty(Long sessionId) {
        GameSession session = getActiveSession(sessionId);

        if (session.getUsedFiftyFifty()) {
            throw new RuntimeException("50/50 jokeri artıq istifadə olunub!");
        }

        Question question = questionRepository.findById(session.getCurrentQuestionId())
                .orElseThrow(() -> new RuntimeException("Sual tapılmadı!"));

        List<String> wrongOptions = new ArrayList<>();
        String correct = question.getCorrectAnswer().toUpperCase();

        // Səhv variantları siyahıya yığırıq
        if (!correct.equals("A")) wrongOptions.add("A");
        if (!correct.equals("B")) wrongOptions.add("B");
        if (!correct.equals("C")) wrongOptions.add("C");
        if (!correct.equals("D")) wrongOptions.add("D");

        // Səhv variantları qarışdırıb ikisini seçirik
        Collections.shuffle(wrongOptions);
        List<String> optionsToRemove = wrongOptions.subList(0, 2);

        // Bazada jokeri işarələyirik
        session.setUsedFiftyFifty(true);
        sessionRepository.save(session);

        return optionsToRemove; // Silinməli olan 2 variantı qaytarırıq
    }

    // 2. Auditoriya Köməyi (Audience Help)
    @Transactional
    public String useAudienceHelp(Long sessionId) {

        GameSession session = sessionRepository.findById(sessionId)
                .filter(s -> !s.getIsGameOver())
                .orElseThrow(() -> new RuntimeException("Aktiv oyun tapılmadı!"));

        if (session.getUsedAudienceHelp()) {
            throw new RuntimeException("Auditoriya köməyi artıq istifadə olunub!");
        }

        // 2. Sualı tap
        Question question = questionRepository.findById(session.getCurrentQuestionId())
                .orElseThrow(() -> new RuntimeException("Sual tapılmadı!"));

        // 3. Jokeri işarələ və yadda saxla
        session.setUsedAudienceHelp(true);
        sessionRepository.save(session);

        // 4. Məntiqi nəticəni qaytar
        return "Auditoriyanın əksəriyyəti " + question.getCorrectAnswer() + " variantına meyillidir.";

    }

    // 3. Dostuna Zəng (Call a Friend)
    @Transactional
    public String useCallFriend(Long sessionId) {
        GameSession session = getActiveSession(sessionId);

        if (session.getUsedCallFriend()) {
            throw new RuntimeException("Dostuna zəng jokeri artıq istifadə olunub!");
        }

        Question question = questionRepository.findById(session.getCurrentQuestionId())
                .orElseThrow(() -> new RuntimeException("Sual tapılmadı!"));

        session.setUsedCallFriend(true);
        sessionRepository.save(session);

        return "Dostun düşünür ki, düzgün cavab " + question.getCorrectAnswer() + " variantıdır.";
    }

    private GameSession getActiveSession(Long sessionId) {
        return sessionRepository.findById(sessionId)
                .filter(s -> !s.getIsGameOver())
                .orElseThrow(() -> new RuntimeException("Aktiv sessiya tapılmadı!"));
    }
}