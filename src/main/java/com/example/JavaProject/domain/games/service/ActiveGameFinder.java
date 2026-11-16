package com.example.JavaProject.domain.games.service;

import com.example.JavaProject.domain.games.entity.GameStatus;
import com.example.JavaProject.domain.games.entity.Games;
import com.example.JavaProject.domain.games.repository.GamesRepository;
import com.example.JavaProject.global.exception.BusinessException;
import com.example.JavaProject.global.exception.ErrorCode;
import com.example.JavaProject.global.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/** 진행 중인 게임을 찾는다. 게임은 동시에 하나만 진행할 수 있다. */
@Component
@RequiredArgsConstructor
public class ActiveGameFinder {

    private final GamesRepository gamesRepository;

    public Games get() {
        List<Games> activeGames = gamesRepository.findAllByStatus(GameStatus.IN_PROGRESS);

        if (activeGames.isEmpty()) {
            throw new ResourceNotFoundException("진행 중인 게임이 없습니다.");
        }

        if (activeGames.size() > 1) {
            throw new BusinessException(
                    ErrorCode.GAME_RULE_VIOLATION,
                    "진행 중인 게임이 여러 개입니다."
            );
        }

        return activeGames.getFirst();
    }
}
