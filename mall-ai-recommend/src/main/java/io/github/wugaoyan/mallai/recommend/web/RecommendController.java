package io.github.wugaoyan.mallai.recommend.web;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.github.wugaoyan.mallai.common.web.ApiResponse;
import io.github.wugaoyan.mallai.recommend.service.RecommendService;
import io.github.wugaoyan.mallai.recommend.web.dto.Recommendation;

@RestController
@RequestMapping("/api/recommend")
public class RecommendController {

    private final RecommendService recommendService;

    public RecommendController(RecommendService recommendService) {
        this.recommendService = recommendService;
    }

    @GetMapping("/{userId}")
    public ApiResponse<List<Recommendation>> recommend(
        @PathVariable("userId") String userId,
        @RequestParam(value = "topN", defaultValue = "10") int topN) {
        return ApiResponse.ok(recommendService.recommend(userId, topN));
    }
}
