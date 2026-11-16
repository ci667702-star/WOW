package com.example.JavaProject.domain.games.service;

import com.example.JavaProject.domain.cards.service.DecreeService;
import com.example.JavaProject.domain.endings.entity.EndReason;
import com.example.JavaProject.domain.endings.service.EndingsService;
import com.example.JavaProject.domain.games.dto.CreateGameRequest;
import com.example.JavaProject.domain.games.dto.GameStateResponse;
import com.example.JavaProject.domain.games.engine.GameState;
import com.example.JavaProject.domain.games.engine.GameStateLoader;
import com.example.JavaProject.domain.games.entity.CompanyIndicators;
import com.example.JavaProject.domain.games.entity.GameStatus;
import com.example.JavaProject.domain.games.entity.Games;
import com.example.JavaProject.domain.games.repository.GamesRepository;
import com.example.JavaProject.global.exception.BusinessException;
import com.example.JavaProject.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 게임 생성과 하루 진행. 명령 카드는 DecreeService, 엔딩 판정은 EndingsService가 맡는다. */
@Service
@RequiredArgsConstructor
public class GamesService {

    /** 요청에 시작 지표가 없을 때 쓰는 기본값 */
    private static final CreateGameRequest.InitialIndicators DEFAULT_INDICATORS =
            new CreateGameRequest.InitialIndicators(50, 50, 50, 50, 1000, 20, 20);

    private final GamesRepository gamesRepository;
    private final ActiveGameFinder activeGameFinder;
    private final GameSetupService gameSetupService;
    private final GameStateLoader stateLoader;
    private final DecreeService decreeService;
    private final EndingsService endingsService;

    @Transactional
    public GameStateResponse createGame(CreateGameRequest request) {
        if (gamesRepository.existsByStatus(GameStatus.IN_PROGRESS)) {
            throw new BusinessException(
                    ErrorCode.GAME_RULE_VIOLATION,
                    "이미 진행 중인 게임이 있습니다."
            );
        }

        CreateGameRequest.InitialIndicators initial =
                request.indicators() == null ? DEFAULT_INDICATORS : request.indicators();
        CompanyIndicators indicators = new CompanyIndicators(
                initial.imperialTrust(),
                initial.staffSupport(),
                initial.organizationControl(),
                initial.publicReputation(),
                initial.budget(),
                initial.staffFatigue(),
                initial.organizationDiscontent()
        );

        Games game = saveGameState(new Games(request.playerName(), indicators));
        gameSetupService.setUp(game);
        decreeService.createDeck(game);
        decreeService.refillHand(game, stateLoader.load(game));
        return GameStateResponse.from(game);
    }

    @Transactional
    public GameStateResponse nextDay() {
        Games game = getOnlyActiveGame();
        game.nextDay();
        progressDay(game);
        return GameStateResponse.from(saveGameState(game));
    }

    @Transactional(readOnly = true)
    public GameStateResponse getCurrentGame() {
        return GameStateResponse.from(getOnlyActiveGame());
    }

    /** 진행 중인 게임을 엔딩 없이 끝낸다. */
    @Transactional
    public GameStateResponse abandon() {
        Games game = getOnlyActiveGame();
        game.finish();
        return GameStateResponse.from(game);
    }

    /** 회사 지표 갱신 규칙을 구현할 자리. 현재 게임을 대상으로 처리한다. */
    @Transactional
    public GameStateResponse updateCompanyIndicators(CompanyIndicators indicators) {
        throw new BusinessException(
                ErrorCode.NOT_IMPLEMENTED,
                "회사 운영 지표 갱신 로직은 아직 구현되지 않았습니다."
        );
    }

    /** 현재 게임에 해결할 명령 카드(덱 또는 손)가 남지 않았는지 */
    @Transactional(readOnly = true)
    public boolean isCardDepleted() {
        return !decreeService.hasRemainingCards(getOnlyActiveGame());
    }

    /** 하루가 지났을 때: 기한 초과 확인 → 엔딩 판정 → 손이 비었으면 다음 명령 지급 */
    private void progressDay(Games game) {
        GameState state = stateLoader.load(game);
        if (decreeService.hasExpiredCard(game)) {
            endingsService.endBy(state, EndReason.DEADLINE_MISSED);
            return;
        }
        if (endingsService.judgeOngoing(state).isEmpty()) {
            decreeService.refillHand(game, state);
        }
    }

    private Games getOnlyActiveGame() {
        return activeGameFinder.get();
    }

    private Games saveGameState(Games game) {
        return gamesRepository.save(game);
    }
}
