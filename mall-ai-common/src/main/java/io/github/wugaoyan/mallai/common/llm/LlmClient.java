package io.github.wugaoyan.mallai.common.llm;

import java.util.List;

/**
 * 大模型客户端抽象。屏蔽具体 provider（OpenAI / DashScope / DeepSeek / 离线 stub）的差异，
 * 上层只依赖 {@code embed} 与 {@code chat} 两个能力。
 */
public interface LlmClient {

    /** 批量文本向量化，返回与入参一一对应的稠密向量。 */
    List<float[]> embed(List<String> inputs);

    /** 单条文本向量化的便捷方法。 */
    default float[] embed(String input) {
        return embed(List.of(input)).get(0);
    }

    /** 多轮对话补全，返回助手的回复文本。 */
    String chat(List<ChatMessage> messages);

    /** 当前生效的 provider 标识，便于日志与排查。 */
    String provider();
}
