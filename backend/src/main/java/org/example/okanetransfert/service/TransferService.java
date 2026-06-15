package org.example.okanetransfert.service;

import org.example.okanetransfert.dto.request.TransferRequestDTO;
import org.example.okanetransfert.dto.response.TransferReceiptDTO;
import org.example.okanetransfert.dto.response.TransferResponseDTO;

import java.util.List;

public interface TransferService {

    TransferReceiptDTO getReceipt(String payoutCode);

    TransferResponseDTO createTransfer(TransferRequestDTO dto);

    TransferResponseDTO payTransfer(String payoutCode);

    TransferResponseDTO cancelTransfer(Long transferId);

    TransferResponseDTO getByCode(String payoutCode);

    List<TransferResponseDTO> getAll();

    List<TransferResponseDTO> getBySender(Long senderId);

    List<TransferResponseDTO> getByBeneficiary(Long beneficiaryId);

    List<TransferResponseDTO> getPaidByBeneficiaryCin(String beneficiaryCin);

    List<TransferResponseDTO> getAgentTransfers();

    List<TransferResponseDTO> getClientTransfers();

    List<TransferResponseDTO> getAllByBeneficiaryCin(String beneficiaryCin);

}
