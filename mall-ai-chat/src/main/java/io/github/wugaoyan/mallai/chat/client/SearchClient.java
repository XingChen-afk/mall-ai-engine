package io.github.wugaoyan.mallai.chat.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import io.github.wugaoyan.mallai.common.web.ApiResponse;

/** 调用语义搜索服务，为客服回答检索相关商品资料（RAG 的 R）。 */
@FeignClient(name = "mall-ai-search-for-chat", url = "${mall.ai.search.url:http://localhost:8082}")
public interface SearchClient {

    @GetMapping("/api/search")
    ApiResponse<List<SearchHitView>> search(
        @RequestParam("q") String query, @RequestParam("topK") int topK);
}
