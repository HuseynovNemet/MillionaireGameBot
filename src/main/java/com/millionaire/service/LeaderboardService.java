package com.millionaire.service;


import com.millionaire.dao.repository.PlayerRepository;
import com.millionaire.dto.PlayerDTO;
import lombok.RequiredArgsConstructor;
import com.millionaire.mapper.GameMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeaderboardService {

    private final PlayerRepository playerRepository;
    private final GameMapper gameMapper;

    // Ən yüksək xal toplayan ilk 10 oyunçunu gətirir
    public List<PlayerDTO> getTopTenPlayers() {
        return playerRepository.findAll(PageRequest.of(0, 10, Sort.by("highScore").descending()))
                .stream()
                .map(gameMapper::toPlayerDto)
                .collect(Collectors.toList());
    }
}