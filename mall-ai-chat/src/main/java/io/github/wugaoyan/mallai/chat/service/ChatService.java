package io.github.wugaoyan.mallai.chat.service;

import java.util.List;

import org.springframework.stereotype.Service;

import io.github.wugaoyan.mallai.chat.client.SearchClient;
import io.github.wugaoyan.mallai.chat.client.SearchHitView;
import io.github.wugaoyan.mallai.chat.memory.ChatMemory;
import io.github.wugaoyan.mallai.chat.memory.ChatTurn;
import io.github.wugaoyan.mallai.chat.web.dto.ChatReply;
import io.github.wugaoyan.mallai.common.llm.ChatMessage;
import io.github.wugaoyan.mallai.common.llm.LlmClient;
import io.github.wugaoyan.mallai.common.web.ApiResponse;

/**
 * 智能客服编排：检索相关商品 -> 拼装提示词 -> 调用大模型 -> 落会话记忆。
 */
@Service
public class ChatService {

    private static final int RETRIEVE_TOP_K = 3;

    private final SearchClient searchClient;
    private final PromptBuilder promptBuilder;
    private final ChatMemory memory;
    private final LlmClient llm;

    public ChatService(
        SearchClient searchClient, PromptBuilder promptBuilder, ChatMemory memory, LlmClient llm) {
        this.searchClient = searchClient;
        this.promptBuilder = promptBuilder;
        this.memory = memory;
        this.llm = llm;
    }

    public ChatReply chat(String conversationId, String userMessage) {
        List<SearchHitView> context = retrieve(userMessage);
        List<ChatTurn> history = memory.history(conversationId);

        List<ChatMessage> prompt = promptBuilder.build(userMessage, context, history);
        String answer = llm.chat(prompt);

        memory.append(conversationId, ChatTurn.user(userMessage));
        memory.append(conversationId, ChatTurn.assistant(answer));

        return new ChatReply(
            conversationId, answer, context.stream().map(SearchHitView::title).toList());
    }

    public List<ChatTurn> history(String conversationId) {
        return memory.history(conversationId);
    }

    private List<SearchHitView> retrieve(String query) {
        ApiResponse<List<SearchHitView>> resp = searchClient.search(query, RETRIEVE_TOP_K);
        return resp != null && resp.data() != null ? resp.data() : List.of();
    }
}
