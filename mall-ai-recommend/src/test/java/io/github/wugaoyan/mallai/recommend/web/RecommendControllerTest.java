package io.github.wugaoyan.mallai.recommend.web;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import io.github.wugaoyan.mallai.recommend.service.RecommendService;
import io.github.wugaoyan.mallai.recommend.web.dto.Recommendation;

@WebMvcTest(RecommendController.class)
class RecommendControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private RecommendService recommendService;

    @Test
    void returnsRecommendations() throws Exception {
        when(recommendService.recommend(eq("u1"), anyInt()))
            .thenReturn(List.of(new Recommendation("p1", "降噪耳机", "数码", 299, 0.88)));

        mvc.perform(get("/api/recommend/u1").param("topN", "3"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data[0].productId").value("p1"));
    }
}
