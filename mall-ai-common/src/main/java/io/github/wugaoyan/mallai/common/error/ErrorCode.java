package io.github.wugaoyan.mallai.common.error;

/**
 * 领域错误码。1xxx 段留给 AI 相关的失败场景。
 */
public enum ErrorCode {
    BAD_REQUEST(400, "请求参数不合法"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL(500, "服务内部错误"),
    LLM_UNAVAILABLE(1001, "大模型服务暂时不可用"),
    EMBEDDING_FAILED(1002, "文本向量化失败"),
    INDEX_NOT_READY(1003, "向量索引尚未就绪");

    private final int code;
    private final String defaultMessage;

    ErrorCode(int code, String defaultMessage) {
        this.code = code;
        this.defaultMessage = defaultMessage;
    }

    public int code() {
        return code;
    }

    public String defaultMessage() {
        return defaultMessage;
    }
}
