package io.github.wugaoyan.mallai.gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/** 全局访问日志：记录方法、路径、状态码与耗时。 */
@Component
public class RequestLogFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(RequestLogFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long start = System.currentTimeMillis();
        ServerHttpRequest request = exchange.getRequest();
        return chain.filter(exchange)
            .doFinally(
                signal -> {
                    long cost = System.currentTimeMillis() - start;
                    log.info(
                        "{} {} -> {} ({}ms)",
                        request.getMethod(),
                        request.getURI().getRawPath(),
                        exchange.getResponse().getStatusCode(),
                        cost);
                });
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
