package org.example.okanetransfert.chatbot.repository;

import org.example.okanetransfert.chatbot.entity.ChatConversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChatConversationRepository extends JpaRepository<ChatConversation, Long> {

    Optional<ChatConversation> findByIdAndClientId(Long id, Long clientId);
}