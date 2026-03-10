package io.github.wugaoyan.mallai.chat.client;

/** 搜索服务命中条目（客服服务侧本地视图）。 */
public record SearchHitView(
    String productId, String title, String category, double price, double score) {
}
