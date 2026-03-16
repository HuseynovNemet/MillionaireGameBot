package com.millionaire.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GameResponse {
    private QuestionDTO question; // Növbəti sual (əgər oyun davam edirsə)
    private Long sessionId;
    private Integer currentLevel;
    private Long totalWinAmount;
    private boolean isGameOver;
    private String message; // "Düzdür!", "Səhvdir!", "Oyun bitdi!"
    
    // Jokerlərin vəziyyəti
    private boolean usedFiftyFifty;
    private boolean usedCallFriend;
    private boolean usedAudienceHelp;
}