package com.demo.chatbox;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatMessage message) {
        String aiReply = chatService.getAiResponse(message.getMessage());
        return ResponseEntity.ok(new ChatResponse(aiReply));
    }
}
