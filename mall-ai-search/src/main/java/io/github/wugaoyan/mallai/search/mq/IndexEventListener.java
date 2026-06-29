package io.github.wugaoyan.mallai.search.mq;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import io.github.wugaoyan.mallai.common.event.MqTopics;
import io.github.wugaoyan.mallai.common.event.ProductIndexedEvent;
import io.github.wugaoyan.mallai.search.service.IndexService;

/** 监听商品索引事件，异步重建向量。 */
@Component
public class IndexEventListener {

    private static final Logger log = LoggerFactory.getLogger(IndexEventListener.class);

    private final IndexService indexService;

    public IndexEventListener(IndexService indexService) {
        this.indexService = indexService;
    }

    @RabbitListener(queues = MqTopics.PRODUCT_INDEX_QUEUE)
    public void onProductIndexed(ProductIndexedEvent event) {
        log.info("收到商品索引事件 productId={}", event.productId());
        indexService.indexFromEvent(event);
    }
}
