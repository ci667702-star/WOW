package com.example.JavaProject.domain.characters.dto;

import com.example.JavaProject.domain.factions.entity.Factions;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CharacterResponse(
        @NotNull int code,
        @NotBlank String message,


) {
    public static CharacterResponse of(CharactersData data, Factions faction) {
        String factionName = (faction != null) ? faction.name() : null;
        return new CharacterResponse(data, factionName);
    }
}
