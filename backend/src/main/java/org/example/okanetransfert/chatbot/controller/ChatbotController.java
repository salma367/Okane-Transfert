package org.example.okanetransfert.chatbot.controller;

import org.example.okanetransfert.chatbot.dto.ChatRequestDTO;
import org.example.okanetransfert.chatbot.dto.ChatResponseDTO;
import org.example.okanetransfert.chatbot.service.ChatbotService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chatbot")
@CrossOrigin(origins = "http://localhost:4200")
public class ChatbotController {

    private final ChatbotService chatbotService;

    public ChatbotController(ChatbotService chatbotService) {
        this.chatbotService = chatbotService;
    }

    @PreAuthorize("hasRole('CLIENT')")
    @PostMapping("/message")
    public ResponseEntity<ChatResponseDTO> sendMessage(@RequestBody ChatRequestDTO request) {
        ChatResponseDTO response = chatbotService.handleMessage(request);
        return ResponseEntity.ok(response);
    }
}
