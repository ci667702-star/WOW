package com.example.JavaProject.domain.events.dto;

import com.example.JavaProject.data.dto.CheckData;
import com.example.JavaProject.data.dto.CostData;
import com.example.JavaProject.data.dto.GameDataItem;
import com.example.JavaProject.data.dto.OutcomeData;
import com.example.JavaProject.global.enums.DecreeType;
import com.example.JavaProject.global.enums.Grade;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * game-data/events/fixed-events.json 의 고정 사건 하나.
 * 고정 사건은 명령(특별지시) 카드를 해결하는 곳이다. 어떤 종류·등급의 카드를 받는지,
 * 받았을 때의 비용·판정·결과가 무엇인지를 resolutions에 적는다.
 */
public record FixedEventData(
        @NotBlank String id,
        @NotBlank String name,
        @NotBlank String description,
        @NotEmpty List<@Valid @NotNull Resolution> resolutions
) implements GameDataItem {

    public FixedEventData {
        resolutions = resolutions == null ? List.of() : resolutions;
    }

    /**
     * 이 사건이 한 종류의 명령 카드를 받아 처리하는 방법.
     *
     * @param decreeType 받는 카드 종류
     * @param grades 받는 카드 등급
     * @param text 화면에 표시할 행동 설명
     * @param cost 필요 자원 (없으면 0)
     * @param check 능력치 판정 (없으면 항상 success)
     * @param success 성공했을 때의 결과
     * @param failure 실패했을 때의 결과 (check가 있을 때만)
     */
    public record Resolution(
            @NotNull DecreeType decreeType,
            @NotEmpty List<@NotNull Grade> grades,
            @NotBlank String text,
            @Valid CostData cost,
            @Valid CheckData check,
            @NotNull @Valid OutcomeData success,
            @Valid OutcomeData failure
    ) {
        public Resolution {
            grades = grades == null ? List.of() : grades;
            cost = cost == null ? new CostData(0) : cost;
        }

        public boolean accepts(DecreeType type, Grade grade) {
            return decreeType == type && grades.contains(grade);
        }
    }
}
