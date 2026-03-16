package com.millionaire.controller;


import com.millionaire.dto.AnswerRequest;
import com.millionaire.dto.GameResponse;
import com.millionaire.dto.PlayerDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.millionaire.service.GameService;
import com.millionaire.service.LeaderboardService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/game")
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;
    private final LeaderboardService leaderboardService;

    // 1. Yeni oyuna başlamaq
    // POST /api/v1/game/start?chatId=12345&username=nemet
    @PostMapping("/start")
    public ResponseEntity<GameResponse> startGame(@RequestParam Long chatId,
                                                  @RequestParam String username) {
        return ResponseEntity.ok(gameService.startNewGame(chatId, username));
    }

    // 2. Cavabı göndərmək
    // POST /api/v1/game/answer
    @PostMapping("/answer")
    public ResponseEntity<GameResponse> submitAnswer(@RequestBody AnswerRequest request) {
        return ResponseEntity.ok(gameService.checkAnswer(request));
    }

    // 3. 50/50 Jokeri istifadə etmək
    // POST /api/v1/game/joker/fifty-fifty/{sessionId}
    @PostMapping("/joker/fifty-fifty/{sessionId}")
    public ResponseEntity<List<String>> useFiftyFifty(@PathVariable Long sessionId) {
        return ResponseEntity.ok(gameService.useFiftyFifty(sessionId));
    }

    // 4. Auditoriya köməyi jokeri istifadə etmək
    // POST /api/v1/game/joker/audience/{sessionId}
    @PostMapping("/joker/audience/{sessionId}")
    public ResponseEntity<String> useAudienceHelp(@PathVariable Long sessionId) {
        return ResponseEntity.ok(gameService.useAudienceHelp(sessionId));
    }

    // 5. Liderlər lövhəsini gətirmək
    // GET /api/v1/game/leaderboard
    @GetMapping("/leaderboard")
    public ResponseEntity<List<PlayerDTO>> getLeaderboard() {
        return ResponseEntity.ok(leaderboardService.getTopTenPlayers());
    }
}