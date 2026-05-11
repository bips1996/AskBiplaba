package com.askbiplaba.web;

import com.askbiplaba.service.AskBiplabaService;
import com.askbiplaba.web.dto.ChatRequest;
import com.askbiplaba.web.dto.ChatResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {

    private final AskBiplabaService askBiplabaService;

    public ChatController(AskBiplabaService askBiplabaService) {
        this.askBiplabaService = askBiplabaService;
    }

    @PostMapping("/api/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        String q = request != null ? request.question() : null;
        String answer = askBiplabaService.answerQuestion(q);
        return new ChatResponse(answer);
    }
}
