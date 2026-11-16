package com.example.JavaProject.domain.games;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 게임 API를 실제 DB(H2)까지 거쳐 확인한다.
 * 테이블 생성 실패는 기동 때 경고로만 남으므로, 실제로 저장·조회해 봐야 드러난다.
 * 테스트마다 롤백되어 "진행 중인 게임은 하나" 규칙이 다른 테스트에 영향을 주지 않는다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class GamesApiTest {

    private static final String NEW_GAME = """
            {
              "playerName": "수문장",
              "indicators": {
                "imperialTrust": 50, "staffSupport": 50, "organizationControl": 50, "publicReputation": 50,
                "budget": 1000, "staffFatigue": 20, "organizationDiscontent": 20
              }
            }
            """;

    @Autowired
    MockMvc mockMvc;

    @Test
    void 새_게임을_만들고_현재_게임으로_조회한다() throws Exception {
        mockMvc.perform(post("/api/v1/games").contentType(MediaType.APPLICATION_JSON).content(NEW_GAME))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.playerName").value("수문장"))
                .andExpect(jsonPath("$.data.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.data.day").value(1))
                .andExpect(jsonPath("$.data.indicators.budget").value(1000));

        mockMvc.perform(get("/api/v1/games/current"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.playerName").value("수문장"));
    }

    @Test
    void 다음_날로_넘기면_day와_turn이_1씩_늘어난다() throws Exception {
        mockMvc.perform(post("/api/v1/games").contentType(MediaType.APPLICATION_JSON).content(NEW_GAME))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/games/nextday"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.day").value(2))
                .andExpect(jsonPath("$.data.turn").value(2));
    }

    @Test
    void 진행_중인_게임이_있으면_새_게임을_만들_수_없다() throws Exception {
        mockMvc.perform(post("/api/v1/games").contentType(MediaType.APPLICATION_JSON).content(NEW_GAME))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/games").contentType(MediaType.APPLICATION_JSON).content(NEW_GAME))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("GAME_RULE_VIOLATION"));
    }
}
