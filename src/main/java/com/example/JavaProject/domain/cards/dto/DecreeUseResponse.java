package com.example.JavaProject.domain.cards.dto;

/**
 * 명령 카드 사용 결과.
 *
 * @param succeeded 사건 판정 성공 여부 (판정이 없는 사건은 항상 true)
 * @param cardConsumed 카드가 깨졌는지. 같은 사건에서 같은 종류·등급을 이미 깬 적이 있으면 false이고 카드는 손에 남는다.
 * @param chance 성공 확률(%). 판정이 없으면 null
 * @param roll 주사위(1~100). 판정이 없으면 null
 * @param summary 이벤트 로그에 남긴 결과 요약
 * @param endingId 이 행동으로 게임이 끝났다면 엔딩 ID
 */
public record DecreeUseResponse(
        boolean succeeded,
        boolean cardConsumed,
        Integer chance,
        Integer roll,
        String summary,
        String endingId
) {
}
