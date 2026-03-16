package com.millionaire.dao.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "players")
@AllArgsConstructor
@Setter
@Getter

public class Player {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    private String fullName;

    @Column(unique = true)
    private Long telegramChatId; 

    private Long highScore;
    private Integer totalGamesPlayed;

    public Player() {
        this.highScore = 0L;
        this.totalGamesPlayed = 0;
    }
}