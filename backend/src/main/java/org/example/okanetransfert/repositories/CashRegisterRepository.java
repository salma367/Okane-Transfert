package org.example.okanetransfert.repositories;

import org.example.okanetransfert.entities.CashRegister;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CashRegisterRepository extends JpaRepository<CashRegister,Long> {
    List<CashRegister> findAllByAgent_AgentId(Long agentId);
    List<CashRegister> findAllByAgency_Id(Long agencyId);
}
