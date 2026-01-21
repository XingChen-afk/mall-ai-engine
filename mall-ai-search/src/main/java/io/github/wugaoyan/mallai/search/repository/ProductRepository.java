package io.github.wugaoyan.mallai.search.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import io.github.wugaoyan.mallai.search.model.ProductDoc;

public interface ProductRepository extends MongoRepository<ProductDoc, String> {

    /** 按销量倒序取热门商品，用于推荐冷启动 / 兜底。 */
    List<ProductDoc> findTop20ByOrderBySalesDesc();

    List<ProductDoc> findByCategory(String category);
}
