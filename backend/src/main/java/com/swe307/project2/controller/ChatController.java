
package com.swe307.project2.controller;

import com.swe307.project2.dto.ChatRequest;
import com.swe307.project2.dto.ChatResponse;
import com.swe307.project2.service.OllamaChatService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final OllamaChatService ollamaChatService;

    public ChatController(OllamaChatService ollamaChatService) {
        this.ollamaChatService = ollamaChatService;
    }

    @PostMapping
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        String response = ollamaChatService.chat(request.message());
        return new ChatResponse(response);
    }
}
