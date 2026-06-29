package io.github.wugaoyan.mallai.search.web;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.github.wugaoyan.mallai.common.web.ApiResponse;
import io.github.wugaoyan.mallai.search.service.SearchService;
import io.github.wugaoyan.mallai.search.web.dto.SearchHit;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping
    public ApiResponse<List<SearchHit>> search(
        @RequestParam("q") String query,
        @RequestParam(value = "topK", defaultValue = "10") int topK) {
        return ApiResponse.ok(searchService.search(query, topK));
    }
}
