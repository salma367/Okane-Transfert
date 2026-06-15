package org.example.okanetransfert.chatbot.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor


public class ChatRequestDTO {

    private Long conversationId;
    private String message;
    private String language;




}