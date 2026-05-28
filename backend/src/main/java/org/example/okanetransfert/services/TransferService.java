package org.example.okanetransfert.services;

import org.example.okanetransfert.dtos.transfer.TransferRequestDTO;
import org.example.okanetransfert.dtos.transfer.TransferResponseDTO;
import org.example.okanetransfert.entities.Transfer;

import java.util.List;

public interface TransferService {

    TransferResponseDTO createTransfer(TransferRequestDTO dto);

    TransferResponseDTO payTransfer(String payoutCode);

    TransferResponseDTO cancelTransfer(Long transferId);

    TransferResponseDTO getByCode(String payoutCode);

    List<TransferResponseDTO> getAll();

    List<TransferResponseDTO> getBySender(Long senderId);

    List<TransferResponseDTO> getByBeneficiary(Long beneficiaryId);

    List<TransferResponseDTO> getByAgent(Long agentId);
}