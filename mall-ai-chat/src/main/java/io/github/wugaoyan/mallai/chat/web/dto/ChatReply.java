package io.github.wugaoyan.mallai.chat.web.dto;

import java.util.List;

/** 客服回复。referencedProducts 列出回答时参考的商品标题，便于前端展示出处。 */
public record ChatReply(String conversationId, String answer, List<String> referencedProducts) {
}
