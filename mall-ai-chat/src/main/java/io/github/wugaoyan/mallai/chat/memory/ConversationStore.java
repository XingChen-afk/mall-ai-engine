package io.github.wugaoyan.mallai.chat.memory;

import java.util.List;

/** 会话历史的存储抽象，便于在 Redis 与内存实现之间切换（测试用内存实现）。 */
public interface ConversationStore {

    List<ChatTurn> load(String conversationId);

    void save(String conversationId, List<ChatTurn> turns);
}
