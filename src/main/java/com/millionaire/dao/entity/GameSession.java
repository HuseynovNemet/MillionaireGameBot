package com.millionaire.dao.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "game_sessions")
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class GameSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "player_id")
    private Player player;

    private Integer currentLevel;
    private Long currentQuestionId;
    private Boolean isGameOver;
    private Long totalWinAmount;
    private Boolean usedFiftyFifty;
    private Boolean usedCallFriend;
    private Boolean usedAudienceHelp;
    private LocalDate startTime;
    private LocalDate endTime;
}