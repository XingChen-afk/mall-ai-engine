package io.github.wugaoyan.mallai.common.web;

import java.util.List;

/**
 * 简单的分页结果。前端只需要 items 与 total 即可渲染分页。
 */
public record PageResult<T>(List<T> items, long total, int page, int size) {

    public static <T> PageResult<T> of(List<T> items, long total, int page, int size) {
        return new PageResult<>(items, total, page, size);
    }

    public static <T> PageResult<T> empty(int page, int size) {
        return new PageResult<>(List.of(), 0, page, size);
    }
}
