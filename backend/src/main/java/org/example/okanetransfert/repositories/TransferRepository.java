package org.example.okanetransfert.repositories;


import org.example.okanetransfert.entities.Transfers;
import org.example.okanetransfert.enums.TransferStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TransferRepository extends JpaRepository<Transfers, Long> {

    Optional<Transfers> findByPayoutCode(String payoutCode);

    List<Transfers> findByStatus(TransferStatus status);

    List<Transfers> findByExpediteurId(Long clientId);

    List<Transfers> findByBeneficiaireId(Long clientId);

}