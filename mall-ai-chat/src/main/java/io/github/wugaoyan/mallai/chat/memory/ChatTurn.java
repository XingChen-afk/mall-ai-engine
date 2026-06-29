package io.github.wugaoyan.mallai.chat.memory;

/** 一轮对话。role 为 user / assistant。 */
public record ChatTurn(String role, String content) {

    public static ChatTurn user(String content) {
        return new ChatTurn("user", content);
    }

    public static ChatTurn assistant(String content) {
        return new ChatTurn("assistant", content);
    }
}
