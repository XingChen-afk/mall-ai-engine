package io.github.wugaoyan.mallai.search.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import io.github.wugaoyan.mallai.search.model.ProductVector;

public interface ProductVectorRepository extends MongoRepository<ProductVector, String> {
}
