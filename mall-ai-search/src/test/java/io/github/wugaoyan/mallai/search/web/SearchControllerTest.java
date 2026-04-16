package io.github.wugaoyan.mallai.search.web;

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

import io.github.wugaoyan.mallai.search.service.SearchService;
import io.github.wugaoyan.mallai.search.web.dto.SearchHit;

@WebMvcTest(SearchController.class)
class SearchControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private SearchService searchService;

    @Test
    void returnsHits() throws Exception {
        when(searchService.search(eq("耳机"), anyInt()))
            .thenReturn(List.of(new SearchHit("p1", "降噪耳机", "数码", 299, 0.92)));

        mvc.perform(get("/api/search").param("q", "耳机").param("topK", "2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data[0].productId").value("p1"))
            .andExpect(jsonPath("$.data[0].title").value("降噪耳机"));
    }
}
