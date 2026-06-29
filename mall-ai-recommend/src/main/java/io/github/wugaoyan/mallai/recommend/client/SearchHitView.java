package io.github.wugaoyan.mallai.recommend.client;

/** 搜索服务返回的命中条目（推荐服务侧的本地视图，避免跨模块依赖）。 */
public record SearchHitView(
    String productId, String title, String category, double price, double score) {
}
