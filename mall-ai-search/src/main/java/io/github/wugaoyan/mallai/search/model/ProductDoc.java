package io.github.wugaoyan.mallai.search.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 商品文档，存放于 MongoDB 的 {@code products} 集合。 */
@Document(collection = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDoc {

    @Id
    private String id;

    private String title;

    private String category;

    private String description;

    private double price;

    /** 销量，推荐冷启动时作为热门度信号。 */
    private long sales;

    /** 拼接用于向量化的文本。 */
    public String toEmbeddingText() {
        return String.join(" ", nullToEmpty(title), nullToEmpty(category), nullToEmpty(description))
            .strip();
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
