package com.millionaire.dao.repository;

import com.millionaire.dao.entity.GameSession;
import com.millionaire.dao.entity.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GameSessionRepository extends JpaRepository<GameSession, Long> {

    Optional<GameSession> findByPlayerAndIsGameOverFalse(Player player);
}