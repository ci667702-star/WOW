package com.example.JavaProject.domain.games.engine;

import com.example.JavaProject.data.dto.EffectData;
import com.example.JavaProject.domain.characters.entity.CharacterStatus;
import com.example.JavaProject.domain.characters.entity.Characters;
import com.example.JavaProject.domain.characters.entity.PoliticalState;
import com.example.JavaProject.domain.characters.entity.Position;
import com.example.JavaProject.domain.characters.entity.StatType;
import com.example.JavaProject.domain.factions.entity.Factions;
import com.example.JavaProject.domain.games.entity.CompanyIndicators;
import com.example.JavaProject.domain.games.entity.Games;
import com.example.JavaProject.global.enums.EffectOperation;
import com.example.JavaProject.global.enums.EffectTarget;
import com.example.JavaProject.global.enums.Grade;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** DB 없이 효과 적용 규칙(범위 보정, 직급에 따른 등급 변경)만 확인한다. */
class EffectApplierTest {

    private final EffectApplier applier = new EffectApplier();
    private final Games game = new Games("수문장", new CompanyIndicators(50, 50, 50, 50, 100, 20, 20));
    private final Factions faction = new Factions(game, "REFORM", 50, 0);
    private final Characters target = new Characters(game, "MGR_001", Position.MANAGER, Grade.SILVER, "FACILITIES",
            faction, new PoliticalState(50, 50, 50, 50, 50, 0), Map.of(StatType.WISDOM, 70));
    private final GameState state = new GameState(game, Map.of("MGR_001", target), Map.of("REFORM", faction), Map.of());

    @Test
    void 수치는_허용_범위를_넘지_않는다() {
        applier.apply(List.of(
                effect(EffectTarget.DECREE_TARGET, null, "LOYALTY", EffectOperation.ADD, 500),
                effect(EffectTarget.DECREE_TARGET, null, "PLAYER_RELATION", EffectOperation.ADD, -500),
                effect(EffectTarget.DECREE_TARGET_FACTION, null, "ATTITUDE", EffectOperation.ADD, -500),
                effect(EffectTarget.COMPANY, null, "BUDGET", EffectOperation.ADD, -5000),
                effect(EffectTarget.COMPANY, null, "IMPERIAL_TRUST", EffectOperation.SET, 150)
        ), state, target);

        assertThat(target.getPoliticalState().getLoyalty()).isEqualTo(100);
        assertThat(target.getPoliticalState().getPlayerRelation()).isEqualTo(-100);
        assertThat(faction.getAttitude()).isEqualTo(-100);
        assertThat(game.getIndicators().getBudget()).isZero();
        assertThat(game.getIndicators().getImperialTrust()).isEqualTo(100);
    }

    @Test
    void 직급이_바뀌면_등급도_함께_바뀌고_퇴출되면_상태가_바뀐다() {
        applier.apply(List.of(
                effect(EffectTarget.CHARACTER, "MGR_001", "POSITION", EffectOperation.SET, "STAFF"),
                effect(EffectTarget.CHARACTER, "MGR_001", "STATUS", EffectOperation.SET, "DISMISSED"),
                effect(EffectTarget.CHARACTER, "MGR_001", "WISDOM", EffectOperation.ADD, -10)
        ), state, null);

        assertThat(target.getPosition()).isEqualTo(Position.STAFF);
        assertThat(target.getGrade()).isEqualTo(Grade.STONE);
        assertThat(target.getStatus()).isEqualTo(CharacterStatus.DISMISSED);
        assertThat(target.getStats()).containsEntry(StatType.WISDOM, 60);
    }

    @Test
    void 대상_파벌이_없으면_파벌_효과는_건너뛴다() {
        Characters independent = new Characters(game, "EMP_002", Position.STAFF, Grade.STONE, "AUDIT",
                null, new PoliticalState(50, 50, 50, 50, 50, 0), Map.of());

        applier.apply(List.of(effect(EffectTarget.DECREE_TARGET_FACTION, null, "ATTITUDE", EffectOperation.ADD, -30)),
                state, independent);

        assertThat(faction.getAttitude()).isZero();
    }

    private static EffectData effect(EffectTarget target, String targetId, String key, EffectOperation op, Object value) {
        return new EffectData(target, targetId, key, op, value);
    }
}
