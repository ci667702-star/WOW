package com.example.JavaProject.domain.cards.repository;

import com.example.JavaProject.domain.cards.entity.CardStatus;
import com.example.JavaProject.domain.cards.entity.Cards;
import com.example.JavaProject.domain.games.entity.Games;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** 게임별 카드 상태를 데이터베이스에서 조회하고 저장한다. */
@Repository
public interface CardsRepository extends JpaRepository<Cards, Long> {
    List<Cards> findAllByGameOrderByIdAsc(Games game);
    
    List<Cards> findAllByGameAndStatusOrderByIdAsc(Games game, CardStatus status);
    
    List<Cards> findAllByGameAndStatusAndEventCode(Games game, CardStatus status, String eventCode);
    
    Optional<Cards> findByIdAndGame(Long id, Games game);
    
    long countByGameAndStatusIn(Games game, Collection<CardStatus> statuses);
}
