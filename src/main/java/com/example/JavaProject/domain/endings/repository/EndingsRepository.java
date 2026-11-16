package com.example.JavaProject.domain.endings.repository;

import com.example.JavaProject.domain.endings.entity.Endings;
import com.example.JavaProject.domain.games.entity.Games;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EndingsRepository extends JpaRepository<Endings, Long> {
    Optional<Endings> findByGame(Games game);
}
