package org.example.okanetransfert.repository;

import org.example.okanetransfert.entity.CashRegister;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CashRegisterRepository extends JpaRepository<CashRegister,Long> {

    @Query("SELECT DISTINCT cr FROM CashRegister cr "
        + "LEFT JOIN FETCH cr.movements m "
        + "LEFT JOIN FETCH m.transfer t "
        + "LEFT JOIN FETCH t.sender "
        + "LEFT JOIN FETCH t.beneficiary "
        + "WHERE cr.agent.agentCode = :agentCode")
    List<CashRegister> findAllByAgent_AgentCode(@Param("agentCode") String agentCode);

    @Query("SELECT DISTINCT cr FROM CashRegister cr "
        + "LEFT JOIN FETCH cr.movements m "
        + "LEFT JOIN FETCH m.transfer t "
        + "LEFT JOIN FETCH t.sender "
        + "LEFT JOIN FETCH t.beneficiary "
        + "WHERE cr.id = :id")
    Optional<CashRegister> findByIdWithMovements(@Param("id") Long id);

    List<CashRegister> findAllByAgent_Id(Long agentId);
    List<CashRegister> findAllByAgency_Id(Long agencyId);
}
