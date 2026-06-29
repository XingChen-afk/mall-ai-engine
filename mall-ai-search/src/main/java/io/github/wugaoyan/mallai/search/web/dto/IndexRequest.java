package io.github.wugaoyan.mallai.search.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

/** 索引 / 入库一个商品的请求体。 */
public record IndexRequest(
    @NotBlank(message = "商品 id 不能为空") String id,
    @NotBlank(message = "标题不能为空") String title,
    String category,
    String description,
    @PositiveOrZero(message = "价格不能为负") double price,
    @PositiveOrZero(message = "销量不能为负") long sales) {
}
