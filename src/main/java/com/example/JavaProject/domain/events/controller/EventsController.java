package com.example.JavaProject.domain.events.controller;

import com.example.JavaProject.domain.events.dto.EventData;
import com.example.JavaProject.domain.events.service.EventsService;
import com.example.JavaProject.global.exception.BusinessException;
import com.example.JavaProject.global.exception.ErrorCode;
import com.example.JavaProject.global.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// TODO(6단계): 사건·연쇄 이벤트 API
@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventsController {

    private final EventsService eventsService;

    // TODO: 작성 중이던 메서드. 컴파일되도록 본문만 채웠고, 어떤 사건을 돌려줄지 정해지면 구현한다.
    @GetMapping("/report")
    public EventData report() {
        throw new BusinessException(ErrorCode.NOT_IMPLEMENTED, "사건 보고 조회는 아직 구현되지 않았습니다.");
    }
}
