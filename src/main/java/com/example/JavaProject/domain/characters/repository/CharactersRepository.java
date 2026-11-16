package com.example.JavaProject.domain.characters.repository;

import com.example.JavaProject.domain.characters.entity.Characters;
import com.example.JavaProject.domain.games.entity.Games;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CharactersRepository extends JpaRepository<Characters, Long> {
    List<Characters> findAllByGameOrderByIdAsc(Games game);
}
