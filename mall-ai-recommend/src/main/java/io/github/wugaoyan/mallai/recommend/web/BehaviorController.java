package io.github.wugaoyan.mallai.recommend.web;

import java.time.Instant;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import io.github.wugaoyan.mallai.common.web.ApiResponse;
import io.github.wugaoyan.mallai.recommend.model.UserEvent;
import io.github.wugaoyan.mallai.recommend.repository.BehaviorRepository;
import io.github.wugaoyan.mallai.recommend.web.dto.BehaviorRequest;

@RestController
@RequestMapping("/api/behavior")
public class BehaviorController {

    private final BehaviorRepository behaviors;

    public BehaviorController(BehaviorRepository behaviors) {
        this.behaviors = behaviors;
    }

    @PostMapping
    public ApiResponse<UserEvent> record(@Valid @RequestBody BehaviorRequest req) {
        UserEvent event =
            UserEvent.builder()
                .userId(req.userId())
                .productId(req.productId())
                .title(req.title())
                .category(req.category())
                .type(req.type())
                .ts(Instant.now())
                .build();
        return ApiResponse.ok(behaviors.save(event));
    }
}
