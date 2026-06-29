package io.github.wugaoyan.mallai.recommend.web.dto;

import jakarta.validation.constraints.NotBlank;

/** 上报一条用户行为。 */
public record BehaviorRequest(
    @NotBlank(message = "userId 不能为空") String userId,
    @NotBlank(message = "productId 不能为空") String productId,
    String title,
    String category,
    @NotBlank(message = "行为类型不能为空") String type) {
}
