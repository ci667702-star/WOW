package com.example.JavaProject.domain.characters.service;

import com.example.JavaProject.data.loader.GameData;
import com.example.JavaProject.domain.characters.dto.CharacterResponse;
import com.example.JavaProject.domain.characters.dto.CharactersData;
import com.example.JavaProject.domain.characters.repository.CharactersRepository;
import com.example.JavaProject.domain.factions.dto.FactionData;
import com.example.JavaProject.global.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

// 인물 기본 정보(JSON)는 GameData에서, 게임별 상태는 CharactersRepository에서 가져온다.
@Slf4j
@Service
@RequiredArgsConstructor
public class CharactersService {

    private final CharactersRepository charactersRepository;
    private final GameData gameData;

    /** 인물 기본 정보 목록. JSON에 적힌 순서(임원 → 관리자 → 직원)대로 돌려준다. */
    public List<CharacterResponse> getCharacters() {
        return gameData.characters().values().stream()
                .map(this::toResponse)
                .toList();
    }

    /** @param id JSON의 인물 ID (예: EXE_001) */
    public CharacterResponse getCharacter(String id) {
        CharactersData data = gameData.characters().get(id);
        if (data == null) {
            throw new ResourceNotFoundException("인물을 찾을 수 없습니다: " + id);
        }
        return toResponse(data);
    }

    private CharacterResponse toResponse(CharactersData data) {
        FactionData faction = data.factionId() == null ? null : gameData.factions().get(data.factionId());
        return CharacterResponse.of(data, faction == null ? null : faction.name());
    }
}
