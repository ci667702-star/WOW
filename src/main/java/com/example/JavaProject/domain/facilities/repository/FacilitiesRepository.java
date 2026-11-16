package com.example.JavaProject.domain.facilities.repository;

import com.example.JavaProject.domain.facilities.entity.Facilities;
import com.example.JavaProject.domain.games.entity.Games;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FacilitiesRepository extends JpaRepository<Facilities, Long> {
    List<Facilities> findAllByGameOrderByIdAsc(Games game);
}
