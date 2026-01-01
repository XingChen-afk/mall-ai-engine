package io.github.wugaoyan.mallai.common.event;

import java.io.Serializable;
import java.time.Instant;

/**
 * 商品被创建 / 更新后发出的事件。搜索服务消费后会重新计算向量并写入索引，
 * 从而把「写入商品」和「构建向量索引」解耦成异步流程。
 */
public record ProductIndexedEvent(
    String productId,
    String title,
    String category,
    String description,
    double price,
    Instant occurredAt)
    implements Serializable {

    public static ProductIndexedEvent of(
        String productId, String title, String category, String description, double price) {
        return new ProductIndexedEvent(productId, title, category, description, price, Instant.now());
    }

    /** 用于向量化的文本：标题 + 类目 + 描述拼接。 */
    public String embeddingText() {
        return String.join(" ", safe(title), safe(category), safe(description)).strip();
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }
}
