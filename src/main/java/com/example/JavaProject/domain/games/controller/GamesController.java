package com.example.JavaProject.domain.games.controller;

import com.example.JavaProject.domain.games.dto.CreateGameRequest;
import com.example.JavaProject.domain.games.dto.GameBoardResponse;
import com.example.JavaProject.domain.games.dto.GameStateResponse;
import com.example.JavaProject.domain.games.service.GameBoardService;
import com.example.JavaProject.domain.games.service.GamesService;
import com.example.JavaProject.global.response.ResultDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// TODO(4단계): 게임 진행·턴·회사 운영 지표 API
@RestController
@RequestMapping("/api/v1/games")
@RequiredArgsConstructor
public class GamesController {

    private final GamesService gamesService;
    private final GameBoardService gameBoardService;

    @PostMapping
    public ResultDto<GameStateResponse> createGame(@Valid @RequestBody CreateGameRequest request) {
        return ResultDto.success(gamesService.createGame(request));
    }

    @GetMapping("/current")
    public ResultDto<GameStateResponse> getCurrentGame() {
        return ResultDto.success(gamesService.getCurrentGame());
    }

    @PostMapping("/nextday")
    public ResultDto<GameStateResponse> nextDay() {
        return ResultDto.success(gamesService.nextDay());
    }

    /** 가장 최근 게임의 화면 정보. 끝난 게임이면 엔딩이 함께 온다. */
    @GetMapping("/board")
    public ResultDto<GameBoardResponse> getBoard() {
        return ResultDto.success(gameBoardService.getLatestBoard());
    }

    /** 진행 중인 게임을 포기한다. */
    @PostMapping("/abandon")
    public ResultDto<GameStateResponse> abandon() {
        return ResultDto.success(gamesService.abandon());
    }
}
