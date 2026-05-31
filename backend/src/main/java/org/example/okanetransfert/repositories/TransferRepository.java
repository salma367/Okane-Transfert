package org.example.okanetransfert.repositories;

import org.example.okanetransfert.entities.Transfer;
import org.example.okanetransfert.enums.TransferStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TransferRepository extends JpaRepository<Transfer, Long> {

    Optional<Transfer> findByPayoutCode(String payoutCode);

    List<Transfer> findByStatus(TransferStatus status);

    List<Transfer> findBySender_Id(Long senderId);

    List<Transfer> findByBeneficiary_Id(Long beneficiaryId);

    List<Transfer> findByAgent_Id(Long agentId);
}