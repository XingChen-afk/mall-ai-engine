package io.github.wugaoyan.mallai.common.llm.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import io.github.wugaoyan.mallai.common.llm.ChatMessage;

/** OpenAI 兼容接口（/chat/completions、/embeddings）的请求与响应载体。 */
public final class OpenAiPayloads {

    private OpenAiPayloads() {
    }

    public record ChatRequest(String model, List<ChatMessage> messages, double temperature) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ChatResponse(List<Choice> choices) {

        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Choice(Message message) {
        }

        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Message(String role, String content) {
        }
    }

    public record EmbeddingRequest(String model, List<String> input) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record EmbeddingResponse(List<Item> data) {

        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Item(int index, List<Double> embedding) {
        }
    }
}
