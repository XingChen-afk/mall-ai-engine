package io.github.wugaoyan.mallai.common.llm;

/**
 * 一条对话消息。role 取值遵循 OpenAI 习惯：system / user / assistant。
 */
public record ChatMessage(String role, String content) {

    public static ChatMessage system(String content) {
        return new ChatMessage("system", content);
    }

    public static ChatMessage user(String content) {
        return new ChatMessage("user", content);
    }

    public static ChatMessage assistant(String content) {
        return new ChatMessage("assistant", content);
    }
}
