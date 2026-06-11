package org.example.okanetransfert.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dto.request.TransferRequestDTO;
import org.example.okanetransfert.dto.response.TransferResponseDTO;
import org.example.okanetransfert.entity.*;
import org.example.okanetransfert.enums.TransferStatus;
import org.example.okanetransfert.mapper.TransferMapper;
import org.example.okanetransfert.repository.*;
import org.example.okanetransfert.service.TransferService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TransferServiceImpl implements TransferService {

    //On n'utilise pas Autowired car on a l'annotation de lombok @RequiredArgsConstructor
    private final TransferRepository transferRepository;
    private final ClientRepository clientRepository;
    private final UserRepository userRepository;
    private final CurrencyRepository currencyRepository;
    private final PricingGridRepository pricingGridRepository;

    @Override
    public TransferResponseDTO createTransfer(TransferRequestDTO dto) {

        // GET AUTHENTICATED AGENT (JWT)
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Agent not found"));

        Agent agent = (Agent) user;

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

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Agent not found"));

        Agent agent = (Agent) user;

        Transfer transfer = transferRepository.findByPayoutCode(payoutCode)
                .orElseThrow(() -> new RuntimeException("Transfer not found"));

        if (!transfer.getAgent().getId().equals(agent.getId())) {
            throw new RuntimeException("You cannot pay this transfer");
        }

        if (transfer.getStatus() != TransferStatus.PENDING) {
            throw new RuntimeException("Transfer cannot be paid! Only pending transfers can be paid.");
        }

        transfer.pay();

        return TransferMapper.toDTO(transferRepository.save(transfer));
    }

    @Override
    public TransferResponseDTO cancelTransfer(Long transferId) {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Agent not found"));

        Agent agent = (Agent) user;

        Transfer transfer = transferRepository.findById(transferId)
                .orElseThrow(() -> new RuntimeException("Transfer not found"));

        if (!transfer.getAgent().getId().equals(agent.getId())) {
            throw new RuntimeException("You cannot cancel this transfer");
        }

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
        return transferRepository.findBySender_Id(senderId)
                .stream()
                .map(TransferMapper::toDTO)
                .toList();
    }

    @Override
    public List<TransferResponseDTO> getByBeneficiary(Long beneficiaryId) {
        return transferRepository.findByBeneficiary_Id(beneficiaryId)
                .stream()
                .map(TransferMapper::toDTO)
                .toList();
    }

    public List<TransferResponseDTO> getClientTransfers() {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Client client = (Client) user;

        return transferRepository.findBySender_IdOrBeneficiary_Id(
                        client.getId(),
                        client.getId()
                ).stream()
                .map(TransferMapper::toDTO)
                .toList();
    }

    // To get Agent's transfers
    @Override
    public List<TransferResponseDTO> getAgentTransfers() {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Agent not found"));

        Agent agent = (Agent) user;

        return transferRepository
                .findByAgent_IdOrderByCreatedAtDesc(agent.getId())
                .stream()
                .map(TransferMapper::toDTO)
                .toList();
    }
}