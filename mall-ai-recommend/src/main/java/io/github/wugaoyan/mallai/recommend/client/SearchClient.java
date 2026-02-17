package io.github.wugaoyan.mallai.recommend.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import io.github.wugaoyan.mallai.common.web.ApiResponse;

/** 调用语义搜索服务做候选召回。生产环境可接入注册中心后改为 {@code lb://mall-ai-search}。 */
@FeignClient(name = "mall-ai-search", url = "${mall.ai.search.url:http://localhost:8082}")
public interface SearchClient {

    @GetMapping("/api/search")
    ApiResponse<List<SearchHitView>> search(
        @RequestParam("q") String query, @RequestParam("topK") int topK);
}
