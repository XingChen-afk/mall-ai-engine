package io.github.wugaoyan.mallai.chat.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.github.wugaoyan.mallai.chat.client.SearchClient;
import io.github.wugaoyan.mallai.chat.client.SearchHitView;
import io.github.wugaoyan.mallai.chat.memory.ChatMemory;
import io.github.wugaoyan.mallai.chat.web.dto.ChatReply;
import io.github.wugaoyan.mallai.common.llm.StubLlmClient;
import io.github.wugaoyan.mallai.common.web.ApiResponse;

class ChatServiceTest {

    private final SearchClient searchClient = mock(SearchClient.class);
    private final ChatMemory memory = mock(ChatMemory.class);
    private final PromptBuilder promptBuilder = new PromptBuilder();
    private final StubLlmClient llm = new StubLlmClient(64);
    private final ChatService service =
        new ChatService(searchClient, promptBuilder, memory, llm);

    @Test
    void answersUsingRetrievedContextAndPersistsTurns() {
        when(searchClient.search(anyString(), anyInt()))
            .thenReturn(
                ApiResponse.ok(List.of(new SearchHitView("p1", "降噪耳机", "数码", 299, 0.9))));
        when(memory.history(anyString())).thenReturn(List.of());

        ChatReply reply = service.chat("c1", "推荐一款耳机");

        assertThat(reply.conversationId()).isEqualTo("c1");
        assertThat(reply.answer()).isNotBlank();
        assertThat(reply.referencedProducts()).containsExactly("降噪耳机");
        // 用户消息 + 助手回复各落一条
        verify(memory, times(2)).append(eq("c1"), any());
    }
}
