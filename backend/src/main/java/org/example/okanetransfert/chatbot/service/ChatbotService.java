package org.example.okanetransfert.chatbot.service;
import org.example.okanetransfert.chatbot.dto.ChatRequestDTO;
import org.example.okanetransfert.chatbot.dto.ChatResponseDTO;
import org.example.okanetransfert.chatbot.entity.ChatConversation;
import org.example.okanetransfert.chatbot.entity.ChatMessage;
import org.example.okanetransfert.chatbot.repository.ChatConversationRepository;
import org.example.okanetransfert.chatbot.repository.ChatMessageRepository;
import org.example.okanetransfert.security.CurrentUserService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ChatbotService {

    private final GroqService groqService;
    private final ChatConversationRepository conversationRepository;
    private final ChatMessageRepository messageRepository;
    private final CurrentUserService currentUserService;

    public ChatbotService(
            GroqService groqService,
            ChatConversationRepository conversationRepository,
            ChatMessageRepository messageRepository,
            CurrentUserService currentUserService
    ) {
        this.groqService = groqService;
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.currentUserService = currentUserService;
    }

    public ChatResponseDTO handleMessage(ChatRequestDTO request) {
        Long clientId = currentUserService.getCurrentClientId();

        String language = normalizeLanguage(request.getLanguage());

        ChatConversation conversation;

        if (request.getConversationId() == null) {
            conversation = ChatConversation.builder()
                    .clientId(clientId)
                    .language(language)
                    .build();

            conversation = conversationRepository.save(conversation);
        } else {
            conversation = conversationRepository
                    .findByIdAndClientId(request.getConversationId(), clientId)
                    .orElseThrow(() -> new RuntimeException("Conversation not found"));
        }

        Long conversationId = conversation.getId();

        messageRepository.save(new ChatMessage(
                conversationId,
                "user",
                request.getMessage()
        ));

        List<ChatMessage> history =
                messageRepository.findTop10ByConversationIdOrderByCreatedAtAsc(conversationId);

        String reply = groqService.askGroqWithHistory(history, language);

        messageRepository.save(new ChatMessage(
                conversationId,
                "assistant",
                reply
        ));

        return new ChatResponseDTO(conversationId, reply);
    }

    private String normalizeLanguage(String language) {
        if ("en".equalsIgnoreCase(language)) {
            return "en";
        }

        if ("ar".equalsIgnoreCase(language)) {
            return "ar";
        }

        return "fr";
    }
}