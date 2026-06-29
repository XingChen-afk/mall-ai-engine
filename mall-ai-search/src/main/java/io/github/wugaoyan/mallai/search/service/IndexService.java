package io.github.wugaoyan.mallai.search.service;

import org.springframework.stereotype.Service;

import io.github.wugaoyan.mallai.common.event.ProductIndexedEvent;
import io.github.wugaoyan.mallai.common.llm.LlmClient;
import io.github.wugaoyan.mallai.common.math.Vectors;
import io.github.wugaoyan.mallai.search.model.ProductDoc;
import io.github.wugaoyan.mallai.search.model.ProductVector;
import io.github.wugaoyan.mallai.search.repository.ProductRepository;
import io.github.wugaoyan.mallai.search.repository.ProductVectorRepository;

/** 负责把商品文本向量化并写入向量集合。 */
@Service
public class IndexService {

    private final ProductRepository products;
    private final ProductVectorRepository vectors;
    private final LlmClient llm;

    public IndexService(
        ProductRepository products, ProductVectorRepository vectors, LlmClient llm) {
        this.products = products;
        this.vectors = vectors;
        this.llm = llm;
    }

    /** 保存商品并重建其向量。 */
    public ProductVector index(ProductDoc product) {
        products.save(product);
        float[] embedding = Vectors.normalize(llm.embed(product.toEmbeddingText()));
        ProductVector vector = new ProductVector(
            product.getId(),
            product.getTitle(),
            product.getCategory(),
            product.getPrice(),
            embedding);
        return vectors.save(vector);
    }

    /** 消费 MQ 事件时只更新向量集合（商品主数据由上游负责）。 */
    public void indexFromEvent(ProductIndexedEvent event) {
        float[] embedding = Vectors.normalize(llm.embed(event.embeddingText()));
        vectors.save(
            new ProductVector(
                event.productId(), event.title(), event.category(), event.price(), embedding));
    }
}
