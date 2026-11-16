package com.example.JavaProject.domain.events.repository;

import com.example.JavaProject.domain.events.entity.EventStatus;
import com.example.JavaProject.domain.events.entity.Events;
import com.example.JavaProject.domain.games.entity.Games;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventsRepository extends JpaRepository<Events, Long> {
    boolean existsByGameAndEventCodeAndStatus(Games game, String eventCode, EventStatus status);
    
    List<Events> findTop30ByGameOrderByIdDesc(Games game);
}
