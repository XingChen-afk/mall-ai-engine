package io.github.wugaoyan.mallai.search.web.dto;

/** 单条搜索命中。score 为查询向量与商品向量的余弦相似度。 */
public record SearchHit(
    String productId, String title, String category, double price, double score) {
}
