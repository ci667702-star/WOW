package com.example.JavaProject.domain.games.engine;

import com.example.JavaProject.domain.characters.entity.Characters;
import com.example.JavaProject.domain.characters.repository.CharactersRepository;
import com.example.JavaProject.domain.facilities.entity.Facilities;
import com.example.JavaProject.domain.facilities.repository.FacilitiesRepository;
import com.example.JavaProject.domain.factions.entity.Factions;
import com.example.JavaProject.domain.factions.repository.FactionsRepository;
import com.example.JavaProject.domain.games.entity.Games;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Component
@RequiredArgsConstructor
public class GameStateLoader {

    private final CharactersRepository charactersRepository;
    private final FactionsRepository factionsRepository;
    private final FacilitiesRepository facilitiesRepository;

    public GameState load(Games game) {
        return new GameState(
                game,
                index(charactersRepository.findAllByGameOrderByIdAsc(game), Characters::getCharacterCode),
                index(factionsRepository.findAllByGameOrderByIdAsc(game), Factions::getFactionCode),
                index(facilitiesRepository.findAllByGameOrderByIdAsc(game), Facilities::getFacilityCode));
    }

    private static <T> Map<String, T> index(List<T> items, Function<T, String> key) {
        Map<String, T> map = new LinkedHashMap<>();
        items.forEach(item -> map.put(key.apply(item), item));
        return map;
    }
}
