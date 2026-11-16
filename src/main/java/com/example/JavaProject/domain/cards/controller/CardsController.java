package com.example.JavaProject.domain.cards.controller;

import com.example.JavaProject.domain.cards.dto.CardActionRequest;
import com.example.JavaProject.domain.cards.dto.CardData;
import com.example.JavaProject.domain.cards.dto.DecreeUseRequest;
import com.example.JavaProject.domain.cards.dto.DecreeUseResponse;
import com.example.JavaProject.domain.cards.service.CardsService;
import com.example.JavaProject.domain.cards.service.DecreeService;
import com.example.JavaProject.global.response.ResultDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 업무 카드와 특별지시 카드에 대한 HTTP 요청을 받는 진입점이다.
 * 요청 형식과 필수값을 확인하고, 실제 카드 조회·선택 규칙은 {@link CardsService}에 맡긴다.
 * 이 컨트롤러에서는 카드 상태를 직접 변경하거나 게임 규칙을 판정하지 않는다.
 */
@RestController
@RequestMapping("/api/v1/cards")
@RequiredArgsConstructor
public class CardsController {

    /** 카드의 조회와 선택 규칙을 처리하는 서비스. 컨트롤러는 이 서비스의 결과를 HTTP 응답으로 감싼다. */
    private final CardsService cardsService;

    /** 명령(특별지시) 카드의 사용 규칙을 처리하는 서비스 */
    private final DecreeService decreeService;

    /**
     * 현재 진행 중인 게임에서 화면에 표시할 카드 목록을 조회한다.
     * 게임 ID를 요청으로 받지 않으며, 현재 게임을 찾는 일과 카드 데이터 조합은 서비스가 담당한다.
     *
     * @return 카드 목록을 담은 공통 성공 응답
     */
    @GetMapping
    public ResultDto<List<CardData>> getCards() {
        return ResultDto.success(cardsService.getCards());
    }

    /**
     * 플레이어가 선택한 카드와 선택지를 처리한다.
     * 요청 본문을 {@link Valid}로 검증한 다음 서비스에 전달한다. 카드가 현재 게임에 속하는지,
     * 지금 선택 가능한 상태인지, 선택지 ID가 그 카드에 실제로 있는지는 서비스에서 확인한다.
     *
     * @param request 카드 식별자와 카드 안에서 고른 선택지 식별자
     * @return 처리가 끝났음을 나타내는 공통 성공 응답
     */
    @PostMapping("/actions")
    public ResultDto<Void> chooseCard(@Valid @RequestBody CardActionRequest request) {
        cardsService.chooseCard(request);
        return ResultDto.success(null);
    }

    /**
     * 손에 든 명령 카드를 고정 사건에서 사용한다.
     * 사건이 이 카드를 받는지, 대상의 등급이 카드 등급 이상인지 등은 {@link DecreeService}가 확인한다.
     *
     * @param cardId 보드의 hand[].id
     * @param request 고정 사건, 대상 인물, 수행 인물(선택)
     * @return 판정 결과와 이벤트 로그 요약
     */
    @PostMapping("/{cardId}/use")
    public ResultDto<DecreeUseResponse> useDecree(@PathVariable Long cardId,
                                                   @Valid @RequestBody DecreeUseRequest request) {
        return ResultDto.success(decreeService.use(cardId, request));
    }
}
