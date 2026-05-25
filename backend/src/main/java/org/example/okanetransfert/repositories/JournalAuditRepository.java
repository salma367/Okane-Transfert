package org.example.okanetransfert.repositories;

import org.example.okanetransfert.entities.JournalAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface JournalAuditRepository extends JpaRepository<JournalAudit,Long> {
    List<JournalAudit> findByTransferId(Long transferId);

    List<JournalAudit> findByPerformedById(Long agentId);

    List<JournalAudit> findByAgencyId(Long agencyId);

    List<JournalAudit> findByAction(String action);

    List<JournalAudit> findByTimeStampBetween(LocalDateTime start, LocalDateTime end);

    List<JournalAudit> findByTransferIdOrderByTimeStampDesc(Long transferId);

}
