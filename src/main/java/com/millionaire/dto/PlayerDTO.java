package com.millionaire.dto;

import lombok.Data;

@Data
public class PlayerDTO {
    private String username;
    private Long highScore;
    private Integer totalGamesPlayed;
}