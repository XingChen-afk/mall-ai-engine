package io.github.wugaoyan.mallai.chat.memory;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class ChatMemoryTest {

    /** 测试用的内存存储，避免依赖 Redis。 */
    static class InMemoryStore implements ConversationStore {
        private final Map<String, List<ChatTurn>> data = new HashMap<>();

        @Override
        public List<ChatTurn> load(String conversationId) {
            return data.getOrDefault(conversationId, List.of());
        }

        @Override
        public void save(String conversationId, List<ChatTurn> turns) {
            data.put(conversationId, new ArrayList<>(turns));
        }
    }

    @Test
    void keepsOnlyTheMostRecentTurnsWithinWindow() {
        ChatMemory memory = new ChatMemory(new InMemoryStore(), 4);
        for (int i = 0; i < 10; i++) {
            memory.append("c1", ChatTurn.user("m" + i));
        }

        List<ChatTurn> history = memory.history("c1");

        assertThat(history).hasSize(4);
        assertThat(history.get(3).content()).isEqualTo("m9");
        assertThat(history.get(0).content()).isEqualTo("m6");
    }

    @Test
    void windowHasSensibleLowerBound() {
        // 即使配置过小，也至少保留 2 轮
        ChatMemory memory = new ChatMemory(new InMemoryStore(), 1);
        memory.append("c2", ChatTurn.user("a"));
        memory.append("c2", ChatTurn.assistant("b"));
        assertThat(memory.history("c2")).hasSize(2);
    }
}
