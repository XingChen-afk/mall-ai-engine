package io.github.wugaoyan.mallai.chat.memory;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** 多轮会话记忆：只保留最近 N 轮，避免提示词无限膨胀。 */
@Component
public class ChatMemory {

    private final ConversationStore store;
    private final int windowSize;

    public ChatMemory(
        ConversationStore store, @Value("${mall.ai.chat.memory-window:10}") int windowSize) {
        this.store = store;
        this.windowSize = Math.max(2, windowSize);
    }

    public List<ChatTurn> history(String conversationId) {
        return store.load(conversationId);
    }

    public void append(String conversationId, ChatTurn turn) {
        List<ChatTurn> turns = new ArrayList<>(store.load(conversationId));
        turns.add(turn);
        if (turns.size() > windowSize) {
            turns = new ArrayList<>(turns.subList(turns.size() - windowSize, turns.size()));
        }
        store.save(conversationId, turns);
    }
}
