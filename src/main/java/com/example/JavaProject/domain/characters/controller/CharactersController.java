package com.example.JavaProject.domain.characters.controller;

import com.example.JavaProject.domain.characters.dto.CharacterResponse;
import com.example.JavaProject.domain.characters.service.CharactersService;
import com.example.JavaProject.global.response.ResultDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/characters")
@RequiredArgsConstructor
public class CharactersController {

    private final CharactersService charactersService;

    @GetMapping
    public ResultDto<List<CharacterResponse>> getCharacters() {
        return ResultDto.success(charactersService.getCharacters());
    }

    /** @param id 인물 ID (예: EXE_001) */
    @GetMapping("/{id}")
    public ResultDto<CharacterResponse> getCharacter(@PathVariable String id) {
        return ResultDto.success(charactersService.getCharacter(id));
    }
}
