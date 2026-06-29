package io.github.wugaoyan.mallai.common.llm;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * 根据配置装配 {@link LlmClient}：离线（缺 provider/key）时用 {@link StubLlmClient}，
 * 否则用 {@link OpenAiCompatibleLlmClient}。各服务只要依赖 mall-ai-common 即可自动获得。
 */
@AutoConfiguration
@EnableConfigurationProperties(LlmProperties.class)
public class LlmAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(LlmClient.class)
    public LlmClient llmClient(LlmProperties props) {
        if (props.offline()) {
            return new StubLlmClient(props.embeddingDim());
        }
        return new OpenAiCompatibleLlmClient(props);
    }
}
