package com.example.JavaProject.domain.games.engine;

import com.example.JavaProject.data.dto.EffectData;
import com.example.JavaProject.domain.characters.entity.CharacterStatus;
import com.example.JavaProject.domain.characters.entity.Characters;
import com.example.JavaProject.domain.characters.entity.Position;
import com.example.JavaProject.domain.facilities.entity.Facilities;
import com.example.JavaProject.domain.facilities.entity.FacilityStatus;
import com.example.JavaProject.domain.factions.entity.Factions;
import com.example.JavaProject.global.enums.EffectOperation;
import org.springframework.stereotype.Component;

import java.util.List;

/** JSON에 적힌 효과를 게임 상태에 적용한다. 값은 StateAccess가 범위를 보정해 쓴다. */
@Component
public class EffectApplier {

    /** @param decreeTarget 특별지시 대상 인물 (없으면 null) */
    public void apply(List<EffectData> effects, GameState state, Characters decreeTarget) {
        for (EffectData effect : effects) {
            switch (effect.target()) {
                case COMPANY -> {
                    var indicators = state.game().getIndicators();
                    StateAccess.write(indicators, effect.key(), next(StateAccess.read(indicators, effect.key()), effect));
                }
                case CHARACTER -> applyToCharacter(state.characters().get(effect.targetId()), effect);
                case DECREE_TARGET -> applyToCharacter(decreeTarget, effect);
                case FACTION -> applyToFaction(state.factions().get(effect.targetId()), effect);
                case DECREE_TARGET_FACTION -> applyToFaction(decreeTarget == null ? null : decreeTarget.getFaction(), effect);
                case FACILITY -> applyToFacility(state.facilities().get(effect.targetId()), effect);
            }
        }
    }

    private void applyToCharacter(Characters character, EffectData effect) {
        if (character == null) {
            return;
        }
        switch (effect.key()) {
            case "POSITION" -> {
                Position position = Position.valueOf((String) effect.value());
                character.changePosition(position, GameRules.gradeOf(position));
            }
            case "STATUS" -> character.changeStatus(CharacterStatus.valueOf((String) effect.value()));
            default -> StateAccess.write(character, effect.key(), next(StateAccess.read(character, effect.key()), effect));
        }
    }

    /** 무소속 인물의 파벌처럼 대상이 없으면 건너뛴다. */
    private void applyToFaction(Factions faction, EffectData effect) {
        if (faction != null) {
            StateAccess.write(faction, effect.key(), next(StateAccess.read(faction, effect.key()), effect));
        }
    }

    private void applyToFacility(Facilities facility, EffectData effect) {
        if (facility == null) {
            return;
        }
        if ("STATUS".equals(effect.key())) {
            facility.setStatus(FacilityStatus.valueOf((String) effect.value()));
        } else {
            StateAccess.write(facility, effect.key(), next(StateAccess.read(facility, effect.key()), effect));
        }
    }

    /** ADD는 현재 값에 더하고 SET은 덮어쓴다. */
    private static long next(long current, EffectData effect) {
        long value = ((Number) effect.value()).longValue();
        return effect.operation() == EffectOperation.ADD ? current + value : value;
    }
}
