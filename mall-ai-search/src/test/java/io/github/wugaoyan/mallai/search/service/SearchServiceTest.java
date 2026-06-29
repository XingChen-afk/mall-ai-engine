package io.github.wugaoyan.mallai.search.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.github.wugaoyan.mallai.common.llm.StubLlmClient;
import io.github.wugaoyan.mallai.search.model.ProductVector;
import io.github.wugaoyan.mallai.search.repository.ProductVectorRepository;
import io.github.wugaoyan.mallai.search.web.dto.SearchHit;

class SearchServiceTest {

    private final StubLlmClient llm = new StubLlmClient(128);
    private final ProductVectorRepository vectors = mock(ProductVectorRepository.class);
    private final SearchService service = new SearchService(vectors, llm);

    private ProductVector vector(String id, String text, String category, double price) {
        return new ProductVector(id, text, category, price, llm.embed(text));
    }

    @Test
    void ranksSemanticallyClosestFirst() {
        ProductVector earphone = vector("p1", "降噪无线蓝牙耳机 数码 耳机", "数码", 299);
        ProductVector table = vector("p2", "北欧风实木餐桌 家居 家具", "家居", 699);
        when(vectors.findAll()).thenReturn(List.of(table, earphone));

        List<SearchHit> hits = service.search("有没有降噪耳机", 2);

        assertThat(hits).hasSize(2);
        assertThat(hits.get(0).productId()).isEqualTo("p1");
        assertThat(hits.get(0).score()).isGreaterThan(hits.get(1).score());
    }

    @Test
    void respectsTopKLimit() {
        when(vectors.findAll())
            .thenReturn(
                List.of(
                    vector("p1", "耳机", "数码", 1),
                    vector("p2", "手机", "数码", 2),
                    vector("p3", "餐桌", "家居", 3)));

        assertThat(service.search("数码", 1)).hasSize(1);
    }
}
