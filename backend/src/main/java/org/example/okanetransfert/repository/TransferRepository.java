package org.example.okanetransfert.repository;

import org.example.okanetransfert.entity.Transfer;
import org.example.okanetransfert.enums.TransferStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TransferRepository extends JpaRepository<Transfer, Long> {

    Optional<Transfer> findByPayoutCode(String payoutCode);

    List<Transfer> findByStatus(TransferStatus status);

    List<Transfer> findBySender_Id(Long senderId);

    List<Transfer> findByBeneficiary_Id(Long beneficiaryId);

    List<Transfer> findByBeneficiary_CinIgnoreCaseAndStatus(String beneficiaryCin, TransferStatus status);

    List<Transfer> findByAgent_Id(Long agentId);

    List<Transfer> findByAgent_IdOrderByCreatedAtDesc(Long agentId);

    List<Transfer> findBySender_IdOrBeneficiary_Id(Long senderId, Long beneficiaryId);

    List<Transfer> findByBeneficiary_CinIgnoreCase(String beneficiaryCin);
    List<Transfer> findByBeneficiary_CinIgnoreCaseAndStatusNot(String beneficiaryCin, TransferStatus status);

}
