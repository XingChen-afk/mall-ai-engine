package io.github.wugaoyan.mallai.chat.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import io.github.wugaoyan.mallai.chat.client.SearchHitView;
import io.github.wugaoyan.mallai.chat.memory.ChatTurn;
import io.github.wugaoyan.mallai.common.llm.ChatMessage;

/**
 * 把「系统设定 + 检索到的商品资料 + 历史对话 + 当前问题」组装成发给大模型的消息序列。
 */
@Component
public class PromptBuilder {

    private static final String SYSTEM_PREFIX =
        "你是电商平台的智能客服。请依据下面检索到的商品资料回答用户问题，"
            + "资料不足时如实说明，不要编造不存在的商品。\n商品资料：\n";

    /** 注入提示词的商品资料上限，避免上下文过长抬高 token 成本。 */
    private static final int MAX_CONTEXT_CHARS = 1200;

    public List<ChatMessage> build(
        String userMessage, List<SearchHitView> context, List<ChatTurn> history) {
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(ChatMessage.system(renderSystem(context)));
        for (ChatTurn turn : history) {
            messages.add(new ChatMessage(turn.role(), turn.content()));
        }
        messages.add(ChatMessage.user(userMessage));
        return messages;
    }

    private String renderSystem(List<SearchHitView> context) {
        StringBuilder sb = new StringBuilder(SYSTEM_PREFIX);
        if (context.isEmpty()) {
            sb.append("（暂无匹配的商品资料）\n");
            return sb.toString();
        }
        for (SearchHitView hit : context) {
            if (sb.length() > MAX_CONTEXT_CHARS) {
                sb.append("- ……（更多资料已省略）\n");
                break;
            }
            sb.append("- ")
                .append(hit.title())
                .append("（类目：")
                .append(hit.category())
                .append("，价格：¥")
                .append(hit.price())
                .append("）\n");
        }
        return sb.toString();
    }
}
