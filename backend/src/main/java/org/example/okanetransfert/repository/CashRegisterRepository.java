package org.example.okanetransfert.repository;

import org.example.okanetransfert.entity.CashRegister;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CashRegisterRepository extends JpaRepository<CashRegister,Long> {
    List<CashRegister> findAllByAgent_AgentCode(String agentCode);


    List<CashRegister> findAllByAgent_Id(Long agentId);

    List<CashRegister> findAllByAgency_Id(Long agencyId);
}
