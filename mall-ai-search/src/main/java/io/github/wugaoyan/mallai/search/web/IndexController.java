package io.github.wugaoyan.mallai.search.web;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.wugaoyan.mallai.common.web.ApiResponse;
import io.github.wugaoyan.mallai.search.model.ProductDoc;
import io.github.wugaoyan.mallai.search.model.ProductVector;
import io.github.wugaoyan.mallai.search.service.IndexService;
import io.github.wugaoyan.mallai.search.web.dto.IndexRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/index")
public class IndexController {

    private final IndexService indexService;

    public IndexController(IndexService indexService) {
        this.indexService = indexService;
    }

    @PostMapping
    public ApiResponse<ProductVector> index(@Valid @RequestBody IndexRequest req) {
        ProductDoc product =
            ProductDoc.builder()
                .id(req.id())
                .title(req.title())
                .category(req.category())
                .description(req.description())
                .price(req.price())
                .sales(req.sales())
                .build();
        return ApiResponse.ok(indexService.index(product));
    }
}
