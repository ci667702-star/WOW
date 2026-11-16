package com.example.JavaProject.domain.games.engine;

import com.example.JavaProject.data.dto.ConditionData;
import com.example.JavaProject.domain.events.entity.EventStatus;
import com.example.JavaProject.domain.events.repository.EventsRepository;
import com.example.JavaProject.domain.factions.entity.RebellionStatus;
import com.example.JavaProject.domain.factions.repository.RebellionsRepository;
import com.example.JavaProject.domain.games.entity.Games;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.OptionalLong;

/** JSON에 적힌 조건을 현재 게임 상태로 판정한다. 대상이 게임에 없으면 그 조건은 거짓이다. */
@Component
@RequiredArgsConstructor
public class ConditionEvaluator {

    private final EventsRepository eventsRepository;
    private final RebellionsRepository rebellionsRepository;

    /** 모두 만족하면 참 (빈 목록은 참) */
    public boolean testAll(List<ConditionData> conditions, GameState state) {
        return conditions.stream().allMatch(condition -> test(condition, state));
    }

    public boolean test(ConditionData condition, GameState state) {
        OptionalLong actual = valueOf(condition, state);
        if (actual.isEmpty()) {
            return false;
        }
        long a = actual.getAsLong();
        long v = condition.value();
        return switch (condition.operator()) {
            case GTE -> a >= v;
            case LTE -> a <= v;
            case GT -> a > v;
            case LT -> a < v;
            case EQ -> a == v;
        };
    }

    private OptionalLong valueOf(ConditionData condition, GameState state) {
        Games game = state.game();
        String key = condition.key();
        return switch (condition.target()) {
            case COMPANY -> OptionalLong.of(StateAccess.read(game.getIndicators(), key));
            case CHARACTER -> {
                var character = state.characters().get(condition.targetId());
                yield character == null ? OptionalLong.empty() : OptionalLong.of(StateAccess.read(character, key));
            }
            case FACTION -> {
                var faction = state.factions().get(condition.targetId());
                yield faction == null ? OptionalLong.empty() : OptionalLong.of(StateAccess.read(faction, key));
            }
            case FACILITY -> {
                var facility = state.facilities().get(condition.targetId());
                yield facility == null ? OptionalLong.empty() : OptionalLong.of(StateAccess.read(facility, key));
            }
            case EVENT -> OptionalLong.of(
                    eventsRepository.existsByGameAndEventCodeAndStatus(game, condition.targetId(), EventStatus.OCCURRED) ? 1 : 0);
            case REBELLION -> OptionalLong.of(
                    rebellionsRepository.existsByGameAndStatus(game, RebellionStatus.SUCCEEDED) ? 1 : 0);
            case GAME -> OptionalLong.of(game.getTurn());
        };
    }
}
