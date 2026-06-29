package io.github.wugaoyan.mallai.chat.web.dto;

import jakarta.validation.constraints.NotBlank;

/** 一次客服提问。conversationId 为空时由服务端新建会话。 */
public record ChatRequest(String conversationId, @NotBlank(message = "消息不能为空") String message) {
}
