package io.github.wugaoyan.mallai.chat.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.github.wugaoyan.mallai.chat.client.SearchHitView;
import io.github.wugaoyan.mallai.chat.memory.ChatTurn;
import io.github.wugaoyan.mallai.common.llm.ChatMessage;

class PromptBuilderTest {

    private final PromptBuilder promptBuilder = new PromptBuilder();

    @Test
    void buildsSystemContextHistoryThenUser() {
        List<ChatMessage> messages =
            promptBuilder.build(
                "有降噪耳机吗",
                List.of(new SearchHitView("p1", "降噪无线耳机", "数码", 299, 0.9)),
                List.of(ChatTurn.user("你好"), ChatTurn.assistant("您好，请问需要什么")));

        assertThat(messages).hasSize(4);
        assertThat(messages.get(0).role()).isEqualTo("system");
        assertThat(messages.get(0).content()).contains("降噪无线耳机").contains("商品资料");
        assertThat(messages.get(messages.size() - 1)).isEqualTo(ChatMessage.user("有降噪耳机吗"));
    }

    @Test
    void noContextStillProducesSystemPrompt() {
        List<ChatMessage> messages = promptBuilder.build("在吗", List.of(), List.of());
        assertThat(messages).hasSize(2);
        assertThat(messages.get(0).content()).contains("暂无匹配");
    }
}
