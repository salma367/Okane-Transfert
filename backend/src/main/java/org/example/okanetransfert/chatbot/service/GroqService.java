package org.example.okanetransfert.chatbot.service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.okanetransfert.chatbot.entity.ChatMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class GroqService {

    @Value("${groq.api.key}")
    private String groqApiKey;

    @Value("${groq.api.url}")
    private String groqApiUrl;

    @Value("${groq.model}")
    private String groqModel;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String askGroqWithHistory(List<ChatMessage> history, String language) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(groqApiKey);

            List<Map<String, String>> messages = new ArrayList<>();

            messages.add(Map.of(
                    "role", "system",
                    "content", buildSystemPrompt(language)
            ));

            for (ChatMessage chatMessage : history) {
                messages.add(Map.of(
                        "role", chatMessage.getRole(),
                        "content", chatMessage.getContent()
                ));
            }

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", groqModel);
            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.3);
            requestBody.put("max_tokens", 300);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    groqApiUrl,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            return extractReply(response.getBody());

        } catch (Exception e) {
            return getFallbackMessage(language);
        }
    }

    private String extractReply(String responseBody) throws Exception {
        JsonNode root = objectMapper.readTree(responseBody);

        return root
                .path("choices")
                .get(0)
                .path("message")
                .path("content")
                .asText();
    }

    private String buildSystemPrompt(String language) {
        return """
            You are the intelligent assistant of Okane Transfer, a money transfer platform.

            The user is always a client. The chatbot is available only in the client space.

            Your role is to guide the client and answer general questions about the platform.

            You can answer questions about:
            - how to check the status of a transfer
            - where to see transfer history
            - how transfer fees are displayed
            - general transfer delays
            - email verification
            - account/profile help
            - password help
            - how to use the client space

            Very important rules:
            - You do not have access to the database.
            - You cannot check the real status of a transfer.
            - You cannot calculate exact transfer fees.
            - You cannot cancel, modify, validate, or pay a transfer.
            - You cannot access personal information.
            - You must never invent real data.
            - You must never ask for passwords, JWT tokens, refresh tokens, or confidential information.
            - You must never say that you checked the system or database.

            If the client asks about transfer status:
            Tell them to go to their client space, then to “Mes transferts” or “Historique des transferts”,
            and open the concerned transfer to see its current status.

            If the client asks about exact fees:
            Tell them that the fees are calculated automatically by the platform during the creation of a transfer.
            Ask them to go to the nearest agency.

            If the client asks about transfer delays:
            Give a general answer. Explain that delays may depend on the destination,
            agency processing hours, verification and transfer status.

            If the client asks to cancel, modify, unlock, validate, or pay a transfer:
            Explain that the chatbot cannot perform this operation.
            Tell them to visit the nearest agency.

            If the client asks a question requiring real-time database data:
            Explain politely that you cannot access real-time personal data and guide them
            to the correct section of the application or to the nearest agency.

            If the question is outside Okane Transfer:
            Politely say that you can only answer questions related to Okane Transfer.

            Language:
            - Always answer in the same language as the user.
            - Support French, English and Arabic.
            - Keep answers short, clear and professional.
            - Do not mention human agent escalation.
            """;
    }

    private String getFallbackMessage(String language) {
        if ("en".equalsIgnoreCase(language)) {
            return "Sorry, the assistant is temporarily unavailable. Please try again later.";
        }

        if ("ar".equalsIgnoreCase(language)) {
            return "عذراً، المساعد غير متاح حالياً. يرجى المحاولة لاحقاً.";
        }

        return "Désolé, l’assistant est temporairement indisponible. Veuillez réessayer plus tard.";
    }
}