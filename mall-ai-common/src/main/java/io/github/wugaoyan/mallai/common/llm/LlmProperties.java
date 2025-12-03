package io.github.wugaoyan.mallai.common.llm;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * 大模型相关配置，前缀 {@code mall.ai.llm}。
 *
 * <p>provider 留空或设为 {@code stub}、或未配置 apiKey 时，会回退到离线确定性实现，
 * 这样在没有任何外部 key 的情况下也能跑通推荐 / 搜索 / 客服的完整链路（CI 即依赖这一点）。
 */
@ConfigurationProperties(prefix = "mall.ai.llm")
public record LlmProperties(
    @DefaultValue("stub") String provider,
    @DefaultValue("https://api.openai.com/v1") String baseUrl,
    @DefaultValue("") String apiKey,
    @DefaultValue("gpt-4o-mini") String chatModel,
    @DefaultValue("text-embedding-3-small") String embeddingModel,
    @DefaultValue("256") int embeddingDim,
    @DefaultValue("0.7") double temperature,
    @DefaultValue("30s") Duration timeout) {

    /** 是否走离线 stub（未配置 provider 或缺少 apiKey）。 */
    public boolean offline() {
        return provider == null
            || provider.isBlank()
            || "stub".equalsIgnoreCase(provider)
            || apiKey == null
            || apiKey.isBlank();
    }
}
