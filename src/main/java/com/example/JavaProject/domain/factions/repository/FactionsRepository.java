package com.example.JavaProject.domain.factions.repository;

import com.example.JavaProject.domain.factions.entity.Factions;
import com.example.JavaProject.domain.games.entity.Games;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FactionsRepository extends JpaRepository<Factions, Long> {
    List<Factions> findAllByGameOrderByIdAsc(Games game);
}
