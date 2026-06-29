package io.github.wugaoyan.mallai.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/** 冒烟测试：确认网关上下文（含路由配置）能正常装配。 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GatewayApplicationTest {

    @Test
    void contextLoads() {
        // 上下文加载成功即视为通过
    }
}
