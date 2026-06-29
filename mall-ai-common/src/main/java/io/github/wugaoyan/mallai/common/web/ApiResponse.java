package io.github.wugaoyan.mallai.common.web;

/**
 * 统一的接口响应外壳。约定 {@code code == 0} 表示成功，其余为业务错误码。
 *
 * @param code    业务码，0 表示成功
 * @param message 提示信息
 * @param data    业务数据，失败时为 {@code null}
 */
public record ApiResponse<T>(int code, String message, T data) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(0, "ok", data);
    }

    public static <T> ApiResponse<T> ok() {
        return new ApiResponse<>(0, "ok", null);
    }

    public static <T> ApiResponse<T> error(int code, String message) {
        return new ApiResponse<>(code, message, null);
    }
}
