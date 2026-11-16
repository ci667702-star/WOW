package com.example.JavaProject.domain.games;

import com.example.JavaProject.domain.cards.entity.CardStatus;
import com.example.JavaProject.domain.cards.entity.Cards;
import com.example.JavaProject.domain.cards.repository.CardsRepository;
import com.example.JavaProject.domain.characters.entity.Characters;
import com.example.JavaProject.domain.characters.entity.Position;
import com.example.JavaProject.domain.characters.repository.CharactersRepository;
import com.example.JavaProject.domain.games.engine.Dice;
import com.example.JavaProject.domain.games.entity.Games;
import com.example.JavaProject.domain.games.repository.GamesRepository;
import com.example.JavaProject.global.enums.Grade;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * README 핵심 루프를 API로 끝까지 확인한다: 새 게임 → 대상이 정해진 명령 지급 → 고정 사건에서 이행 → 바로 다음 명령 → 엔딩.
 * 주사위는 고정값으로 바꿔 결과가 매번 같게 한다. 테스트마다 롤백된다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class GamePlayTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    GamesRepository gamesRepository;
    @Autowired
    CardsRepository cardsRepository;
    @Autowired
    CharactersRepository charactersRepository;

    @MockitoBean
    Dice dice;

    @BeforeEach
    void fixDice() {
        // 카드도 대상도 후보 중 첫 번째: 첫 명령은 척결·돌, 대상은 사마현(EXE_002)
        given(dice.pick(anyInt())).willReturn(0);
        given(dice.rollPercent()).willReturn(1);   // 판정은 항상 성공
    }

    @Test
    void 새_게임을_시작하면_대상이_정해진_첫_명령을_지급한다() throws Exception {
        startGame();

        mockMvc.perform(get("/api/v1/games/board"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.game.day").value(1))
                .andExpect(jsonPath("$.data.game.indicators.budget").value(1000))
                .andExpect(jsonPath("$.data.characters", hasSize(8)))
                .andExpect(jsonPath("$.data.fixedEvents", hasSize(5)))
                .andExpect(jsonPath("$.data.hand", hasSize(1)))
                .andExpect(jsonPath("$.data.hand[0].cardCode").value("DECREE_PURGE_STONE"))
                .andExpect(jsonPath("$.data.hand[0].targetId").value("EXE_002"))
                .andExpect(jsonPath("$.data.hand[0].deadlineDay").value(7))
                .andExpect(jsonPath("$.data.hand[0].options[0].eventId").value("FIX_DISCIPLINARY_COMMITTEE"))
                .andExpect(jsonPath("$.data.hand[0].options[0].selfChance").value(35))
                .andExpect(jsonPath("$.data.hand[0].options[0].executorChances.EXE_003").value(60))
                .andExpect(jsonPath("$.data.hand[0].options[0].executorChances.EXE_002").doesNotExist())
                .andExpect(jsonPath("$.data.deckRemaining").value(7))
                .andExpect(jsonPath("$.data.log[0].summary", containsString("사마현")));
    }

    @Test
    void 명령을_이행하면_효과가_적용되고_바로_다음_명령이_온다() throws Exception {
        startGame();

        use(handCardId(), "FIX_DISCIPLINARY_COMMITTEE", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.succeeded").value(true))
                .andExpect(jsonPath("$.data.cardConsumed").value(true))
                .andExpect(jsonPath("$.data.chance").value(35));   // 50 + 직접 처리 40 - 난이도 55

        Characters target = character("EXE_002");
        assertThat(target.getPosition()).isEqualTo(Position.STAFF);
        assertThat(target.getGrade()).isEqualTo(Grade.STONE);
        assertThat(latestGame().getIndicators().getOrganizationControl()).isEqualTo(58);

        mockMvc.perform(get("/api/v1/games/board"))
                .andExpect(jsonPath("$.data.game.day").value(1))
                .andExpect(jsonPath("$.data.hand", hasSize(1)))
                .andExpect(jsonPath("$.data.hand[0].cardCode").value("DECREE_PURGE_SILVER"))
                .andExpect(jsonPath("$.data.hand[0].deadlineDay").value(7))
                .andExpect(jsonPath("$.data.deckRemaining").value(6));
    }

    @Test
    void 수행_인물을_지정하면_그_인물의_능력치로_판정하고_피로가_쌓인다() throws Exception {
        startGame();
        int fatigueBefore = character("EXE_003").getPoliticalState().getFatigue();

        use(handCardId(), "FIX_DISCIPLINARY_COMMITTEE", "EXE_003")
                .andExpect(jsonPath("$.data.chance").value(60));   // 50 + 연화선 정치력 65 - 55

        assertThat(character("EXE_003").getPoliticalState().getFatigue()).isEqualTo(fatigueBefore + 10);
    }

    @Test
    void 카드를_받지_않는_사건과_대상_본인이나_총재에게_수행을_맡기는_것은_거부한다() throws Exception {
        startGame();
        Long cardId = handCardId();

        use(cardId, "FIX_PRIVATE_BANQUET", null)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.msg", containsString("받지 않습니다")));
        use(cardId, "FIX_DISCIPLINARY_COMMITTEE", "EXE_002")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.msg", containsString("대상")));
        use(cardId, "FIX_DISCIPLINARY_COMMITTEE", "EXE_001")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.msg", containsString("총재")));

        assertThat(cardsRepository.findById(cardId).orElseThrow().getStatus()).isEqualTo(CardStatus.IN_HAND);
    }

    @Test
    void 지급되는_명령의_대상은_카드_등급_이상이고_총재가_아니다() throws Exception {
        given(dice.pick(anyInt())).willReturn(1);   // 척결·은, 대상 후보(금·은 인물) 중 두 번째
        startGame();

        mockMvc.perform(get("/api/v1/games/board"))
                .andExpect(jsonPath("$.data.hand[0].cardCode").value("DECREE_PURGE_SILVER"))
                .andExpect(jsonPath("$.data.hand[0].targetId").value("EXE_003"));
    }

    @Test
    void 같은_사건에서_같은_종류_등급의_카드는_한_번만_깨진다() throws Exception {
        startGame();
        use(handCardId(), "FIX_DISCIPLINARY_COMMITTEE", null)
                .andExpect(jsonPath("$.data.cardConsumed").value(true));
        cardsRepository.findAllByGameAndStatusOrderByIdAsc(latestGame(), CardStatus.IN_HAND)
                .forEach(card -> cardsRepository.delete(card));   // 다음 명령 대신 같은 카드 사본을 쥐여 준다

        Cards copy = new Cards(latestGame(), "DECREE_PURGE_STONE", CardStatus.IN_DECK);
        copy.issue(1, 7, "EMP_001");
        cardsRepository.save(copy);

        use(copy.getId(), "FIX_DISCIPLINARY_COMMITTEE", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.cardConsumed").value(false));
        assertThat(copy.getStatus()).isEqualTo(CardStatus.IN_HAND);
    }

    @Test
    void 기한_안에_명령을_이행하지_못하면_게임이_끝난다() throws Exception {
        startGame();
        for (int day = 2; day <= 7; day++) {
            nextDay().andExpect(jsonPath("$.data.status").value("IN_PROGRESS"));
        }

        nextDay().andExpect(jsonPath("$.data.status").value("FINISHED"));

        mockMvc.perform(get("/api/v1/games/board"))
                .andExpect(jsonPath("$.data.ending.id").value("END_DECREE_EXPIRED"))
                .andExpect(jsonPath("$.data.ending.reason").value("DEADLINE_MISSED"))
                .andExpect(jsonPath("$.data.hand", hasSize(0)));
    }

    @Test
    void 예산이_바닥나면_조직_붕괴_엔딩으로_끝난다() throws Exception {
        mockMvc.perform(post("/api/v1/games").contentType(MediaType.APPLICATION_JSON).content("""
                        { "playerName": "수문장", "indicators": {
                          "imperialTrust": 50, "staffSupport": 50, "organizationControl": 50, "publicReputation": 50,
                          "budget": 0, "staffFatigue": 20, "organizationDiscontent": 20 } }
                        """))
                .andExpect(status().isOk());

        nextDay().andExpect(jsonPath("$.data.status").value("FINISHED"));
        mockMvc.perform(get("/api/v1/games/board"))
                .andExpect(jsonPath("$.data.ending.id").value("END_COLLAPSE"));
    }

    @Test
    void 끝까지_플레이하면_반드시_엔딩으로_끝난다() throws Exception {
        startGame();

        for (int step = 0; step < 100; step++) {
            String board = mockMvc.perform(get("/api/v1/games/board")).andReturn().getResponse().getContentAsString();
            if ("FINISHED".equals(JsonPath.read(board, "$.data.game.status"))) {
                assertThat((String) JsonPath.read(board, "$.data.ending.id")).isNotBlank();
                return;
            }
            List<String> events = JsonPath.read(board, "$.data.hand[0].options[*].eventId");
            if (events.isEmpty()) {
                nextDay().andExpect(status().isOk());
            } else {
                Integer cardId = JsonPath.read(board, "$.data.hand[0].id");
                use(cardId.longValue(), events.getFirst(), null).andExpect(status().isOk());
            }
        }
        throw new AssertionError("100번 안에 게임이 끝나지 않았습니다.");
    }

    @Test
    void 진행_중인_게임을_포기하면_새_게임을_시작할_수_있다() throws Exception {
        startGame();
        mockMvc.perform(post("/api/v1/games/abandon"))
                .andExpect(jsonPath("$.data.status").value("FINISHED"));
        startGame();
    }

    // ------------------------------------------------------------------------------------

    private void startGame() throws Exception {
        mockMvc.perform(post("/api/v1/games").contentType(MediaType.APPLICATION_JSON).content("{\"playerName\":\"수문장\"}"))
                .andExpect(status().isOk());
    }

    private ResultActions nextDay() throws Exception {
        return mockMvc.perform(post("/api/v1/games/nextday"));
    }

    private ResultActions use(Long cardId, String eventId, String executorId) throws Exception {
        String executor = executorId == null ? "null" : "\"" + executorId + "\"";
        return mockMvc.perform(post("/api/v1/cards/{id}/use", cardId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"eventId\":\"%s\",\"executorId\":%s}".formatted(eventId, executor)));
    }

    private Games latestGame() {
        return gamesRepository.findFirstByOrderByIdDesc().orElseThrow();
    }

    private Long handCardId() {
        return cardsRepository.findAllByGameAndStatusOrderByIdAsc(latestGame(), CardStatus.IN_HAND).getFirst().getId();
    }

    private Characters character(String code) {
        return charactersRepository.findAllByGameOrderByIdAsc(latestGame()).stream()
                .filter(c -> c.getCharacterCode().equals(code))
                .findFirst()
                .orElseThrow();
    }
}
