package com.example.JavaProject.domain.games.service;

import com.example.JavaProject.domain.games.dto.GameBoardResponse;
import com.example.JavaProject.domain.games.repository.GamesRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class GameBoardService {
    private final GamesRepository gamesRepository;

    public GameBoardService(GamesRepository gamesRepository) {
        this.gamesRepository = gamesRepository;
    }


    public GameBoardResponse getLatestBoard() {
        return;
    }
}
