package io.github.wugaoyan.mallai.search.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import io.github.wugaoyan.mallai.common.llm.StubLlmClient;
import io.github.wugaoyan.mallai.search.model.ProductDoc;
import io.github.wugaoyan.mallai.search.model.ProductVector;
import io.github.wugaoyan.mallai.search.repository.ProductRepository;
import io.github.wugaoyan.mallai.search.repository.ProductVectorRepository;

class IndexServiceTest {

    private final StubLlmClient llm = new StubLlmClient(128);
    private final ProductRepository products = mock(ProductRepository.class);
    private final ProductVectorRepository vectors = mock(ProductVectorRepository.class);
    private final IndexService service = new IndexService(products, vectors, llm);

    @Test
    void savesProductAndItsVector() {
        when(vectors.save(any(ProductVector.class))).thenAnswer(i -> i.getArgument(0));
        ProductDoc product =
            ProductDoc.builder()
                .id("p1")
                .title("降噪耳机")
                .category("数码")
                .description("主动降噪")
                .price(299)
                .build();

        ProductVector saved = service.index(product);

        verify(products).save(product);
        assertThat(saved.getProductId()).isEqualTo("p1");
        assertThat(saved.getEmbedding()).hasSize(128);
    }
}
