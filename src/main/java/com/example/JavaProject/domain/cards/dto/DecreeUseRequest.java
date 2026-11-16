package com.example.JavaProject.domain.cards.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 손에 든 명령 카드를 고정 사건에서 사용한다. 대상은 명령이 지급될 때 이미 정해져 있다.
 *
 * @param eventId 고정 사건 ID (예: FIX_DISCIPLINARY_COMMITTEE)
 * @param executorId 명령을 수행할 인물 ID. 비우면 책임자가 직접 처리한다.
 */
public record DecreeUseRequest(
        @NotBlank String eventId,
        String executorId
) {
}
