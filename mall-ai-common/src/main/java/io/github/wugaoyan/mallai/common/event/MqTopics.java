package io.github.wugaoyan.mallai.common.event;

/**
 * RabbitMQ 拓扑常量。生产者（商品写入侧）与消费者（搜索服务建索引侧）共用，
 * 避免交换机 / 队列 / routingKey 的字符串散落在各处。
 */
public final class MqTopics {

    private MqTopics() {
    }

    /** 主题交换机。 */
    public static final String EXCHANGE = "mall.ai.exchange";

    /** 商品索引队列。 */
    public static final String PRODUCT_INDEX_QUEUE = "mall.ai.product.index";

    /** 商品索引事件的路由键。 */
    public static final String PRODUCT_INDEX_ROUTING_KEY = "product.indexed";
}
