package com.example.JavaProject.domain.games.repository;

import com.example.JavaProject.domain.games.entity.GameStatus;
import com.example.JavaProject.domain.games.entity.Games;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GamesRepository extends JpaRepository<Games, Long> {
    boolean existsByStatus(GameStatus status);
    List<Games> findAllByStatus(GameStatus status);
    /** 가장 최근에 만든 게임 (끝난 게임 포함) */
    Optional<Games> findFirstByOrderByIdDesc();
}
