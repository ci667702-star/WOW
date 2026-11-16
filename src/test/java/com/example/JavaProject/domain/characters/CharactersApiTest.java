package com.example.JavaProject.domain.characters;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** 실제 game-data로 인물 조회 API를 확인한다. */
@SpringBootTest
@AutoConfigureMockMvc
class CharactersApiTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void 인물_목록을_JSON에_적힌_순서대로_돌려준다() throws Exception {
        mockMvc.perform(get("/api/v1/characters"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(8)))
                .andExpect(jsonPath("$.data[0].id").value("EXE_001"))
                .andExpect(jsonPath("$.data[7].id").value("EMP_002"));
    }

    @Test
    void 인물_한_명을_소속_파벌_이름과_함께_돌려준다() throws Exception {
        mockMvc.perform(get("/api/v1/characters/EXE_002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("사마현(司馬玄)"))
                .andExpect(jsonPath("$.data.position").value("DIRECTOR"))
                .andExpect(jsonPath("$.data.grade").value("GOLD"))
                .andExpect(jsonPath("$.data.factionName").value("야심파"))
                .andExpect(jsonPath("$.data.stats.WISDOM").value(85));
    }

    @Test
    void 비공개_정보는_응답에_담지_않는다() throws Exception {
        mockMvc.perform(get("/api/v1/characters/EXE_002"))
                .andExpect(jsonPath("$.data.stats.POLITICS").doesNotExist())
                .andExpect(jsonPath("$.data.stats.LEADERSHIP").doesNotExist())
                .andExpect(jsonPath("$.data.stats.ADMINISTRATION").doesNotExist())
                .andExpect(jsonPath("$.data.stats.INTELLIGENCE").doesNotExist())
                .andExpect(jsonPath("$.data.personality").doesNotExist())
                .andExpect(jsonPath("$.data.ambition").doesNotExist())
                .andExpect(jsonPath("$.data.initialState").doesNotExist());
    }

    @Test
    void 무소속_인물은_파벌_정보가_없다() throws Exception {
        mockMvc.perform(get("/api/v1/characters/EMP_002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.factionId").doesNotExist())
                .andExpect(jsonPath("$.data.factionName").doesNotExist());
    }

    @Test
    void 없는_인물은_404로_응답한다() throws Exception {
        mockMvc.perform(get("/api/v1/characters/NO_SUCH"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("RESOURCE_NOT_FOUND"));
    }
}
