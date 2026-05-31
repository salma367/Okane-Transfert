package org.example.okanetransfert.repositories;

import org.example.okanetransfert.entities.Agent;
import org.example.okanetransfert.entities.Agency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AgentRepository extends JpaRepository<Agent, Long> {


    List<Agent> findByStatus(Boolean status);

    Optional<Agent> findByAgentCode(String agentCode);

    boolean existsByAgentCode(String agentCode);

    List<Agent> findByAgency(Agency agency);

    List<Agent> findByAgencyId(Long agencyId);

    List<Agent> findByAgencyIdAndStatus(Long agencyId, Boolean status);

}
