package com.millionaire.dao.repository;

import com.millionaire.dao.entity.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {

    Optional<Player> findByTelegramChatId(Long chatId);

    Boolean existsByUsername(String username);
}