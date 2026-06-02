package org.example.okanetransfert.repository;

import org.example.okanetransfert.entity.Agent;
import org.example.okanetransfert.entity.Agency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface AgentRepository extends JpaRepository<Agent, Long> {


    List<Agent> findByStatus(Boolean status);

    Optional<Agent> findByAgentCode(String agentCode);

    boolean existsByAgentCode(String agentCode);

    List<Agent> findByAgency(Agency agency);

    List<Agent> findByAgencyId(Long agencyId);

    Optional<Agent> findByEmail(String email);

    List<Agent> findByAgencyIdAndStatus(Long agencyId, Boolean status);

    List<Agent> findByAgentCodeIn(Collection<String> agentCodes);

}
