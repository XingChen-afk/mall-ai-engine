package io.github.wugaoyan.mallai.chat.web;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import io.github.wugaoyan.mallai.chat.memory.ChatTurn;
import io.github.wugaoyan.mallai.chat.service.ChatService;
import io.github.wugaoyan.mallai.chat.web.dto.ChatReply;
import io.github.wugaoyan.mallai.chat.web.dto.ChatRequest;
import io.github.wugaoyan.mallai.common.web.ApiResponse;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ApiResponse<ChatReply> chat(@Valid @RequestBody ChatRequest req) {
        String conversationId =
            (req.conversationId() == null || req.conversationId().isBlank())
                ? UUID.randomUUID().toString()
                : req.conversationId();
        return ApiResponse.ok(chatService.chat(conversationId, req.message()));
    }

    @GetMapping("/{conversationId}/history")
    public ApiResponse<List<ChatTurn>> history(@PathVariable("conversationId") String conversationId) {
        return ApiResponse.ok(chatService.history(conversationId));
    }
}
