package org.example.okanetransfert.repositories;

import org.example.okanetransfert.entities.Agent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgentRepository extends JpaRepository<Agent, Long> {
}
