package io.github.wugaoyan.mallai.search.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.github.wugaoyan.mallai.common.event.MqTopics;

/** RabbitMQ 拓扑与 JSON 消息转换器。 */
@Configuration
public class MessagingConfig {

    @Bean
    public TopicExchange mallAiExchange() {
        return new TopicExchange(MqTopics.EXCHANGE, true, false);
    }

    @Bean
    public Queue productIndexQueue() {
        return new Queue(MqTopics.PRODUCT_INDEX_QUEUE, true);
    }

    @Bean
    public Binding productIndexBinding(Queue productIndexQueue, TopicExchange mallAiExchange) {
        return BindingBuilder.bind(productIndexQueue)
            .to(mallAiExchange)
            .with(MqTopics.PRODUCT_INDEX_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
