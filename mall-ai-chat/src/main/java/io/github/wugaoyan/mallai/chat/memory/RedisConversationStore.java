package io.github.wugaoyan.mallai.chat.memory;

import java.time.Duration;
import java.util.List;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.github.wugaoyan.mallai.common.error.BusinessException;
import io.github.wugaoyan.mallai.common.error.ErrorCode;

/** 把会话历史以 JSON 串存进 Redis，带 TTL 自动过期。 */
@Component
public class RedisConversationStore implements ConversationStore {

    private static final String KEY_PREFIX = "chat:conv:";
    private static final Duration TTL = Duration.ofHours(2);

    private final StringRedisTemplate redis;
    private final ObjectMapper mapper;

    public RedisConversationStore(StringRedisTemplate redis, ObjectMapper mapper) {
        this.redis = redis;
        this.mapper = mapper;
    }

    @Override
    public List<ChatTurn> load(String conversationId) {
        String json = redis.opsForValue().get(KEY_PREFIX + conversationId);
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return mapper.readValue(json, new TypeReference<List<ChatTurn>>() {});
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.INTERNAL, "会话历史反序列化失败", e);
        }
    }

    @Override
    public void save(String conversationId, List<ChatTurn> turns) {
        try {
            String json = mapper.writeValueAsString(turns);
            redis.opsForValue().set(KEY_PREFIX + conversationId, json, TTL);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.INTERNAL, "会话历史序列化失败", e);
        }
    }
}
