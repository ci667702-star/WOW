package com.example.JavaProject.domain.games.engine;

import com.example.JavaProject.domain.characters.entity.Characters;
import com.example.JavaProject.domain.facilities.entity.Facilities;
import com.example.JavaProject.domain.factions.entity.Factions;
import com.example.JavaProject.domain.games.entity.Games;

import java.util.Map;

/**
 * 판정과 효과 적용에 쓰는 한 게임의 현재 상태. 맵의 키는 JSON ID다.
 * 엔티티는 영속 상태라서 값을 바꾸면 트랜잭션이 끝날 때 저장된다.
 */
public record GameState(
        Games game,
        Map<String, Characters> characters,
        Map<String, Factions> factions,
        Map<String, Facilities> facilities
) {
}
