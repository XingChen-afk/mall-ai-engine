package io.github.wugaoyan.mallai.search.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 商品向量，存放于 {@code product_vectors} 集合。与商品同 id，便于回查。
 * embedding 在写入前已做 L2 归一化。
 */
@Document(collection = "product_vectors")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductVector {

    @Id
    private String productId;

    private String title;

    private String category;

    private double price;

    private float[] embedding;
}
