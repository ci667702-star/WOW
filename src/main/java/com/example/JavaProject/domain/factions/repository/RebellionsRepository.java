package com.example.JavaProject.domain.factions.repository;

import com.example.JavaProject.domain.factions.entity.RebellionStatus;
import com.example.JavaProject.domain.factions.entity.Rebellions;
import com.example.JavaProject.domain.games.entity.Games;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RebellionsRepository extends JpaRepository<Rebellions, Long> {
    boolean existsByGameAndStatus(Games game, RebellionStatus status);
}
