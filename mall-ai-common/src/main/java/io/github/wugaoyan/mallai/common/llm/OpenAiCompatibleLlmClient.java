package io.github.wugaoyan.mallai.common.llm;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import io.github.wugaoyan.mallai.common.error.BusinessException;
import io.github.wugaoyan.mallai.common.error.ErrorCode;
import io.github.wugaoyan.mallai.common.llm.dto.OpenAiPayloads.ChatRequest;
import io.github.wugaoyan.mallai.common.llm.dto.OpenAiPayloads.ChatResponse;
import io.github.wugaoyan.mallai.common.llm.dto.OpenAiPayloads.EmbeddingRequest;
import io.github.wugaoyan.mallai.common.llm.dto.OpenAiPayloads.EmbeddingResponse;

/**
 * 调用 OpenAI 兼容接口的客户端。DashScope（通义千问 compatible-mode）、DeepSeek、
 * Moonshot 等都暴露同一套 {@code /chat/completions} 与 {@code /embeddings} 协议，
 * 只需替换 baseUrl 与 model 即可复用。
 */
public class OpenAiCompatibleLlmClient implements LlmClient {

    private final LlmProperties props;
    private final RestClient http;

    public OpenAiCompatibleLlmClient(LlmProperties props) {
        this(props, defaultRestClient(props));
    }

    OpenAiCompatibleLlmClient(LlmProperties props, RestClient http) {
        this.props = props;
        this.http = http;
    }

    private static RestClient defaultRestClient(LlmProperties props) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        int timeout = (int) props.timeout().toMillis();
        factory.setConnectTimeout(timeout);
        factory.setReadTimeout(timeout);
        return RestClient.builder()
            .baseUrl(props.baseUrl())
            .requestFactory(factory)
            .defaultHeader("Authorization", "Bearer " + props.apiKey())
            .build();
    }

    @Override
    public List<float[]> embed(List<String> inputs) {
        try {
            EmbeddingResponse resp = http.post()
                .uri("/embeddings")
                .body(new EmbeddingRequest(props.embeddingModel(), inputs))
                .retrieve()
                .body(EmbeddingResponse.class);
            if (resp == null || resp.data() == null) {
                throw new BusinessException(ErrorCode.EMBEDDING_FAILED, "embedding 响应为空");
            }
            List<float[]> out = new ArrayList<>(resp.data().size());
            for (EmbeddingResponse.Item item : resp.data()) {
                out.add(toFloatArray(item.embedding()));
            }
            return out;
        } catch (RestClientException e) {
            throw callFailed("embedding", e);
        }
    }

    @Override
    public String chat(List<ChatMessage> messages) {
        try {
            ChatResponse resp = http.post()
                .uri("/chat/completions")
                .body(new ChatRequest(props.chatModel(), messages, props.temperature()))
                .retrieve()
                .body(ChatResponse.class);
            if (resp == null || resp.choices() == null || resp.choices().isEmpty()) {
                throw new BusinessException(ErrorCode.LLM_UNAVAILABLE, "chat 响应为空");
            }
            return resp.choices().get(0).message().content();
        } catch (RestClientException e) {
            throw callFailed("chat", e);
        }
    }

    @Override
    public String provider() {
        return props.provider();
    }

    private BusinessException callFailed(String api, RestClientException e) {
        return new BusinessException(
            ErrorCode.LLM_UNAVAILABLE, "调用 " + api + " 接口失败: " + e.getMessage(), e);
    }

    private static float[] toFloatArray(List<Double> values) {
        float[] arr = new float[values.size()];
        for (int i = 0; i < values.size(); i++) {
            arr[i] = values.get(i).floatValue();
        }
        return arr;
    }
}
