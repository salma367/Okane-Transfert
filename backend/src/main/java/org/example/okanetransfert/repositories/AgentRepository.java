package org.example.okanetransfert.repositories;

import org.example.okanetransfert.entities.Agent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AgentRepository extends JpaRepository<Agent, Long> {

    Optional<Agent> findByEmail(String email);

    Optional<Agent> findByPhoneNumber(String phoneNumber);
}