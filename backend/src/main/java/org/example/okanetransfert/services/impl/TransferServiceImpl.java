package org.example.okanetransfert.services.impl;

import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dtos.transfer.TransferRequestDTO;
import org.example.okanetransfert.dtos.transfer.TransferResponseDTO;
import org.example.okanetransfert.entities.*;
import org.example.okanetransfert.enums.TransferStatus;
import org.example.okanetransfert.mappers.TransferMapper;
import org.example.okanetransfert.repositories.*;
import org.example.okanetransfert.services.TransferService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TransferServiceImpl implements TransferService {

    private final TransferRepository transferRepository;
    private final ClientRepository clientRepository;
    private final AgentRepository agentRepository;
    private final CurrencyRepository currencyRepository;
    private final PricingGridRepository pricingGridRepository;

    @Override
    public TransferResponseDTO createTransfer(TransferRequestDTO dto) {

        // VALIDATION METIER
        if (dto.getSentAmount() <= 0) {
            throw new RuntimeException("Transfer amount must be greater than 0");
        }

        if (dto.getSenderId().equals(dto.getBeneficiaryId())) {
            throw new RuntimeException("Sender and beneficiary cannot be the same person");
        }

        // FETCH ENTITIES
        Client sender = clientRepository.findById(dto.getSenderId())
                .orElseThrow(() -> new RuntimeException("Sender not found"));

        Client beneficiary = clientRepository.findById(dto.getBeneficiaryId())
                .orElseThrow(() -> new RuntimeException("Beneficiary not found"));

        Agent agent = agentRepository.findById(dto.getAgentId())
                .orElseThrow(() -> new RuntimeException("Agent not found"));

        Currency sendingCurrency = currencyRepository.findById(dto.getSendingCurrencyId())
                .orElseThrow(() -> new RuntimeException("Sending currency not found"));

        Currency receivedCurrency = currencyRepository.findById(dto.getReceivedCurrencyId())
                .orElseThrow(() -> new RuntimeException("Received currency not found"));

        PricingGrid grid = pricingGridRepository.findById(dto.getPricingGridId())
                .orElseThrow(() -> new RuntimeException("Pricing grid not found"));

        // BUSINESS LOGIC
        double cost = grid.getFixedCost()
                + (dto.getSentAmount() * grid.getPercentageFee() / 100);

        //this logic could be changed
        double receivedAmount = dto.getSentAmount() - cost;

        if (receivedAmount <= 0) {
            throw new RuntimeException("Received amount must be greater than 0");
        }

        // CREATE ENTITY
        Transfer transfer = Transfer.builder()
                .sender(sender)
                .beneficiary(beneficiary)
                .agent(agent)
                .sendingCurrency(sendingCurrency)
                .receivedCurrency(receivedCurrency)
                .pricingGrid(grid)
                .sentAmount(dto.getSentAmount())
                .cost(cost)
                .receivedAmount(receivedAmount)
                .payoutMethod(dto.getPayoutMethod())
                .status(TransferStatus.PENDING)
                .build();

        transfer.generatePayoutCode();

        return TransferMapper.toDTO(transferRepository.save(transfer));
    }

    @Override
    public TransferResponseDTO payTransfer(String payoutCode) {

        Transfer transfer = transferRepository.findByPayoutCode(payoutCode)
                .orElseThrow(() -> new RuntimeException("Transfer not found"));

        if (transfer.getStatus() != TransferStatus.PENDING) {
            throw new RuntimeException("Transfer cannot be paid! Only pending transfers can be paid.");
        }

        transfer.pay();

        return TransferMapper.toDTO(transferRepository.save(transfer));
    }

    @Override
    public TransferResponseDTO cancelTransfer(Long transferId) {

        Transfer transfer = transferRepository.findById(transferId)
                .orElseThrow(() -> new RuntimeException("Transfer not found"));

        if (transfer.getStatus() == TransferStatus.PAID) {
            throw new RuntimeException("Cannot cancel a paid transfer! Only pending transfers can be canceled");
        }

        transfer.cancel();

        return TransferMapper.toDTO(transferRepository.save(transfer));
    }

    @Override
    public TransferResponseDTO getByCode(String payoutCode) {
        return TransferMapper.toDTO(
                transferRepository.findByPayoutCode(payoutCode)
                        .orElseThrow(() -> new RuntimeException("Transfer not found"))
        );
    }

    @Override
    // Fetch all Transfer entities from the database
    // Convert each Transfer entity into a TransferResponseDTO using the mapper
    // Stream is used to transform the list in a functional way:
    // Transfer -> DTO mapping for each element
    public List<TransferResponseDTO> getAll() {
        return transferRepository.findAll()
                .stream()
                .map(TransferMapper::toDTO)
                .toList();
    }

    @Override
    public List<TransferResponseDTO> getBySender(Long senderId) {
        return transferRepository.findBySenderUserId(senderId)
                .stream()
                .map(TransferMapper::toDTO)
                .toList();
    }

    @Override
    public List<TransferResponseDTO> getByBeneficiary(Long beneficiaryId) {
        return transferRepository.findByBeneficiaryUserId(beneficiaryId)
                .stream()
                .map(TransferMapper::toDTO)
                .toList();
    }

    @Override
    public List<TransferResponseDTO> getByAgent(Long agentId) {
        return transferRepository.findByAgentUserId(agentId)
                .stream()
                .map(TransferMapper::toDTO)
                .toList();
    }
}