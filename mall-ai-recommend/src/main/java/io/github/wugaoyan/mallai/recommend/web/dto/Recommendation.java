package io.github.wugaoyan.mallai.recommend.web.dto;

/** 一条推荐结果。score 为综合排序分。 */
public record Recommendation(
    String productId, String title, String category, double price, double score) {
}
