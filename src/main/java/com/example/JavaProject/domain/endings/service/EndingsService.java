package com.example.JavaProject.domain.endings.service;

import com.example.JavaProject.data.loader.GameData;
import com.example.JavaProject.domain.endings.dto.EndingData;
import com.example.JavaProject.domain.endings.entity.EndReason;
import com.example.JavaProject.domain.endings.entity.Endings;
import com.example.JavaProject.domain.endings.repository.EndingsRepository;
import com.example.JavaProject.domain.games.engine.ConditionEvaluator;
import com.example.JavaProject.domain.games.engine.GameState;
import com.example.JavaProject.domain.games.entity.Games;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.function.Predicate;

/**
 * 엔딩 판정. game-data의 엔딩을 priority 순으로 검사해 처음 만족하는 것으로 게임을 끝낸다.
 * 호출하는 쪽의 트랜잭션 안에서 실행된다.
 */
@Service
@RequiredArgsConstructor
public class EndingsService {

    private final EndingsRepository endingsRepository;
    private final ConditionEvaluator conditionEvaluator;
    private final GameData gameData;

    /** 진행 중 판정: 목표 달성이나 패배 조건을 만족하면 끝낸다. 카드 소진·기한 초과 엔딩과 조건 없는 엔딩은 보지 않는다. */
    public Optional<Endings> judgeOngoing(GameState state) {
        return decide(state, ending -> ending.reason() != EndReason.DECK_EXHAUSTED
                && ending.reason() != EndReason.DEADLINE_MISSED
                && !ending.conditions().isEmpty());
    }

    /** 명령 카드를 모두 처리한 뒤의 최종 판정. 조건 없는 엔딩이 있어 반드시 하나가 정해진다(GameDataValidator가 보장). */
    public Endings judgeFinal(GameState state) {
        return decide(state, ending -> ending.reason() != EndReason.DEADLINE_MISSED)
                .orElseThrow(() -> new IllegalStateException("최종 판정에 맞는 엔딩이 없습니다."));
    }

    /** 원인이 이미 정해진 종료 (예: 기한 초과) */
    public Endings endBy(GameState state, EndReason reason) {
        EndingData ending = gameData.endings().stream()
                .filter(e -> e.reason() == reason)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(reason + " 엔딩이 game-data에 없습니다."));
        return finish(state.game(), ending);
    }

    public Optional<Endings> findByGame(Games game) {
        return endingsRepository.findByGame(game);
    }

    private Optional<Endings> decide(GameState state, Predicate<EndingData> candidate) {
        return gameData.endings().stream()
                .filter(candidate)
                .filter(ending -> conditionEvaluator.testAll(ending.conditions(), state))
                .findFirst()
                .map(ending -> finish(state.game(), ending));
    }

    private Endings finish(Games game, EndingData ending) {
        game.finish();
        return endingsRepository.save(new Endings(game, ending.id(), ending.type(), ending.reason(), game.getTurn()));
    }
}
