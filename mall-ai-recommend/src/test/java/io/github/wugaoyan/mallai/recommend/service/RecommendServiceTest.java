package io.github.wugaoyan.mallai.recommend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import io.github.wugaoyan.mallai.common.llm.StubLlmClient;
import io.github.wugaoyan.mallai.common.web.ApiResponse;
import io.github.wugaoyan.mallai.recommend.client.SearchClient;
import io.github.wugaoyan.mallai.recommend.client.SearchHitView;
import io.github.wugaoyan.mallai.recommend.model.UserEvent;
import io.github.wugaoyan.mallai.recommend.repository.BehaviorRepository;
import io.github.wugaoyan.mallai.recommend.web.dto.Recommendation;

class RecommendServiceTest {

    private final StubLlmClient llm = new StubLlmClient(64);
    private final BehaviorRepository behaviors = mock(BehaviorRepository.class);
    private final SearchClient searchClient = mock(SearchClient.class);
    private final RecommendService service = new RecommendService(behaviors, searchClient, llm);

    @Test
    void recommendsBasedOnRecentBehavior() {
        when(behaviors.findTop20ByUserIdOrderByTsDesc("u1"))
            .thenReturn(
                List.of(
                    UserEvent.builder()
                        .userId("u1")
                        .title("降噪耳机")
                        .category("数码")
                        .type("view")
                        .ts(Instant.now())
                        .build()));
        when(searchClient.search(anyString(), anyInt()))
            .thenReturn(
                ApiResponse.ok(
                    List.of(
                        new SearchHitView("p1", "降噪耳机", "数码", 299, 0.9),
                        new SearchHitView("p2", "实木餐桌", "家居", 699, 0.3))));

        List<Recommendation> recs = service.recommend("u1", 2);

        assertThat(recs).hasSize(2);
        assertThat(recs.get(0).productId()).isEqualTo("p1");
    }

    @Test
    void coldStartFallsBackToPopularQuery() {
        ReflectionTestUtils.setField(service, "coldStartQuery", "热门");
        when(behaviors.findTop20ByUserIdOrderByTsDesc("u2")).thenReturn(List.of());
        when(searchClient.search(eq("热门"), anyInt()))
            .thenReturn(ApiResponse.ok(List.of(new SearchHitView("p9", "热卖商品", "数码", 1, 0.5))));

        List<Recommendation> recs = service.recommend("u2", 5);

        assertThat(recs).extracting(Recommendation::productId).containsExactly("p9");
    }
}
