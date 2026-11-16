package com.example.JavaProject.domain.games.service;

import com.example.JavaProject.data.loader.GameData;
import com.example.JavaProject.domain.characters.dto.CharactersData;
import com.example.JavaProject.domain.characters.entity.Characters;
import com.example.JavaProject.domain.characters.entity.PoliticalState;
import com.example.JavaProject.domain.characters.repository.CharactersRepository;
import com.example.JavaProject.domain.facilities.entity.Facilities;
import com.example.JavaProject.domain.facilities.repository.FacilitiesRepository;
import com.example.JavaProject.domain.factions.dto.FactionData;
import com.example.JavaProject.domain.factions.entity.FactionRelations;
import com.example.JavaProject.domain.factions.entity.Factions;
import com.example.JavaProject.domain.factions.repository.FactionRelationsRepository;
import com.example.JavaProject.domain.factions.repository.FactionsRepository;
import com.example.JavaProject.domain.games.entity.Games;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 새 게임에 파벌·파벌 관계·인물·시설을 JSON 초기값으로 만든다. */
@Service
@RequiredArgsConstructor
public class GameSetupService {

    private final GameData gameData;
    private final FactionsRepository factionsRepository;
    private final FactionRelationsRepository factionRelationsRepository;
    private final CharactersRepository charactersRepository;
    private final FacilitiesRepository facilitiesRepository;

    public void setUp(Games game) {
        Map<String, Factions> factions = new LinkedHashMap<>();
        for (FactionData data : gameData.factions().values()) {
            factions.put(data.id(), new Factions(game, data.id(), data.initialInfluence(), data.initialAttitude()));
        }
        factionsRepository.saveAll(factions.values());

        List<FactionRelations> relations = new ArrayList<>();
        for (FactionData data : gameData.factions().values()) {
            data.relations().forEach((other, value) ->
                    relations.add(new FactionRelations(factions.get(data.id()), factions.get(other), value)));
        }
        factionRelationsRepository.saveAll(relations);

        charactersRepository.saveAll(gameData.characters().values().stream()
                .map(data -> newCharacter(game, data, factions))
                .toList());

        facilitiesRepository.saveAll(gameData.facilities().values().stream()
                .map(data -> new Facilities(game, data.id(), data.initialDurability(), data.initialStatus()))
                .toList());
    }

    private static Characters newCharacter(Games game, CharactersData data, Map<String, Factions> factions) {
        CharactersData.InitialState initial = data.initialState();
        PoliticalState state = new PoliticalState(initial.loyalty(), initial.influence(), initial.ambition(),
                initial.discontent(), initial.fatigue(), initial.playerRelation());
        Factions faction = data.factionId() == null ? null : factions.get(data.factionId());
        return new Characters(game, data.id(), data.position(), data.grade(), data.department(), faction, state, data.stats());
    }
}
