package com.example.JavaProject.domain.cards.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CardResult(
        @NotBlank String cardId,
        // 필드 이름이 빠져 컴파일되지 않던 부분. @NotBlank는 문자열 전용이라 객체에는 @NotNull을 쓴다.
        List<@Valid @NotNull CardData> cards
) {
}
