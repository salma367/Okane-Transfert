package org.example.okanetransfert.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dto.request.TransferRequestDTO;
import org.example.okanetransfert.dto.response.TransferReceiptDTO;
import org.example.okanetransfert.dto.response.TransferResponseDTO;
import org.example.okanetransfert.entity.*;
import org.example.okanetransfert.enums.MouvementType;
import org.example.okanetransfert.enums.TransferStatus;
import org.example.okanetransfert.mapper.TransferMapper;
import org.example.okanetransfert.repository.*;
import org.example.okanetransfert.service.ExchangeRateService;
import org.example.okanetransfert.service.TransferService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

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
    private final CorridorRepository corridorRepository;
    private final ExchangeRateService exchangeRateService;
    private final CashRegisterRepository cashRegisterRepository;
    private final CashRegisterMouvementRepository cashRegisterMouvementRepository;

    @Override
    public TransferReceiptDTO getReceipt(String payoutCode) {
        Transfer t = transferRepository.findByPayoutCode(payoutCode)
                .orElseThrow(() -> new RuntimeException("Payout code introuvable."));

        return TransferReceiptDTO.builder()
                .payoutCode(t.getPayoutCode())
                .senderName(t.getSender().getFirstName() + " " + t.getSender().getLastName())
                .senderCin(t.getSender().getCin())
                .beneficiaryName(t.getBeneficiary().getFirstName() + " " + t.getBeneficiary().getLastName())
                .beneficiaryCin(t.getBeneficiary().getCin())
                .sentAmount(t.getSentAmount())
                .sendingCurrency(t.getSendingCurrency().getCode())
                .appliedRate(t.getAppliedRate())
                .receivedAmount(t.getReceivedAmount())
                .receivedCurrency(t.getReceivedCurrency().getCode())
                .cost(t.getCost())
                .createdAt(t.getCreatedAt())
                .paidAt(t.getPaidAt())
                .agentName(t.getAgent().getFirstName() + " " + t.getAgent().getLastName())
                .corridorLabel(TransferMapper.buildCorridorLabelPublic(t))
                .build();
    }

    @Override
    public TransferResponseDTO createTransfer(TransferRequestDTO dto) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Agent not found"));

        Agent agent = (Agent) user;

        // CHECK OPEN CASH REGISTER
        CashRegister cashRegister = cashRegisterRepository.findAllByAgent_Id(agent.getId())
                .stream()
                .filter(cr -> !cr.isClosed())
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Votre caisse est fermée. Impossible de créer un transfert."));

        if (dto.getSentAmount() <= 0) {
            throw new RuntimeException("Transfer amount must be greater than 0");
        }

        String senderCin = dto.getSenderCin().trim();
        String beneficiaryCin = dto.getBeneficiaryCin().trim();

        if (senderCin.equalsIgnoreCase(beneficiaryCin)) {
            throw new RuntimeException("Sender and beneficiary cannot be the same person");
        }

        Client sender = clientRepository.findByCin(senderCin)
                .orElseThrow(() -> new RuntimeException("Sender CIN introuvable."));

        Client beneficiary = clientRepository.findByCin(beneficiaryCin)
                .orElseThrow(() -> new RuntimeException("Beneficiary CIN introuvable."));

        Currency sendingCurrency = currencyRepository.findById(dto.getSendingCurrencyId())
                .orElseThrow(() -> new RuntimeException("Sending currency not found"));

        Currency receivedCurrency = currencyRepository.findById(dto.getReceivedCurrencyId())
                .orElseThrow(() -> new RuntimeException("Received currency not found"));

        Corridor corridor = corridorRepository.findById(dto.getCorridorId())
                .orElseThrow(() -> new RuntimeException("Corridor not found"));

        if (!corridor.isActive()) {
            throw new RuntimeException("Corridor is inactive");
        }

        PricingGrid grid = pricingGridRepository
                .findByCorridorAndAmountMinLessThanEqualAndAmountMaxGreaterThanEqual(
                        corridor, dto.getSentAmount(), dto.getSentAmount()
                )
                .orElseThrow(() -> new RuntimeException("No pricing grid found for this corridor and amount"));

        double appliedRate = exchangeRateService.getRate(
                sendingCurrency.getCode(), receivedCurrency.getCode()
        );

        double cost = corridor.getFixedCost() + dto.getSentAmount() * grid.getPercentageFee() / 100;
        double receivedAmount = (dto.getSentAmount() - cost) * appliedRate;

        if (receivedAmount <= 0) {
            throw new RuntimeException("Received amount must be greater than 0");
        }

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
                .appliedRate(appliedRate)
                .payoutMethod(dto.getPayoutMethod())
                .status(TransferStatus.PENDING)
                .expiredAt(LocalDateTime.now().plusMonths(1))
                .build();

        transfer.generatePayoutCode();
        Transfer saved = transferRepository.save(transfer);

        // SENDING movement — records the amount received into the cash register
        CashRegisterMovement movement = new CashRegisterMovement();
        movement.setCashRegister(cashRegister);
        movement.setTransfer(saved);
        movement.setType(MouvementType.SENDING);
        movement.setAmount(BigDecimal.valueOf(dto.getSentAmount()));
        movement.setDate(LocalDate.now());
        cashRegisterMouvementRepository.save(movement);

        return TransferMapper.toDTO(saved);
    }

    @Override
    @Transactional(noRollbackFor = RuntimeException.class)
    public TransferResponseDTO payTransfer(String payoutCode) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Agent not found"));

        Agent agent = (Agent) user;

        // CHECK OPEN CASH REGISTER
        CashRegister cashRegister = cashRegisterRepository.findAllByAgent_Id(agent.getId())
                .stream()
                .filter(cr -> !cr.isClosed())
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Votre caisse est fermée. Impossible de payer un transfert."));

        // CHECK SUFFICIENT BALANCE
        BigDecimal balance = computeBalance(cashRegister);

        Transfer transfer = transferRepository.findByPayoutCode(payoutCode)
                .orElseThrow(() -> new RuntimeException("Payout code introuvable."));

        if (!transfer.getAgent().getId().equals(agent.getId())) {
            throw new RuntimeException("You cannot pay this transfer");
        }

        refreshExpiration(transfer);

        if (transfer.getStatus() == TransferStatus.EXPIRED) {
            throw new RuntimeException("Ce transfert est expiré.");
        }

        if (transfer.getStatus() != TransferStatus.PENDING) {
            throw new RuntimeException("Transfer cannot be paid! Only pending transfers can be paid.");
        }

        BigDecimal payout = BigDecimal.valueOf(transfer.getReceivedAmount());

        if (balance.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Solde insuffisant : votre caisse est vide.");
        }

        if (balance.compareTo(payout) < 0) {
            throw new RuntimeException(
                "Solde insuffisant : solde disponible " + balance + ", montant requis " + payout + "."
            );
        }

        transfer.pay();
        Transfer saved = transferRepository.save(transfer);

        // PAYOUT movement — deducts from cash register
        CashRegisterMovement movement = new CashRegisterMovement();
        movement.setCashRegister(cashRegister);
        movement.setTransfer(saved);
        movement.setType(MouvementType.PAYOUT);
        movement.setAmount(payout);
        movement.setDate(LocalDate.now());
        cashRegisterMouvementRepository.save(movement);

        return TransferMapper.toDTO(saved);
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
        Transfer transfer = transferRepository.findByPayoutCode(payoutCode)
                .orElseThrow(() -> new RuntimeException("Payout code introuvable."));

        refreshExpiration(transfer);

        return TransferMapper.toDTO(transfer);
    }

    @Override
    // Fetch all Transfer entities from the database
    // Convert each Transfer entity into a TransferResponseDTO using the mapper
    // Stream is used to transform the list in a functional way:
    // Transfer -> DTO mapping for each element
    public List<TransferResponseDTO> getAll() {
        return transferRepository.findAll()
                .stream()
                .peek(this::refreshExpiration)
                .map(TransferMapper::toDTO)
                .toList();
    }

    @Override
    public List<TransferResponseDTO> getBySender(Long senderId) {
        return transferRepository.findBySender_Id(senderId)
                .stream()
                .peek(this::refreshExpiration)
                .map(TransferMapper::toDTO)
                .toList();
    }

    @Override
    public List<TransferResponseDTO> getByBeneficiary(Long beneficiaryId) {
        return transferRepository.findByBeneficiary_Id(beneficiaryId)
                .stream()
                .peek(this::refreshExpiration)
                .map(TransferMapper::toDTO)
                .toList();
    }

    @Override
    public List<TransferResponseDTO> getPaidByBeneficiaryCin(String beneficiaryCin) {
        return transferRepository
                .findByBeneficiary_CinIgnoreCaseAndStatus(beneficiaryCin, TransferStatus.PAID)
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

        Stream<Transfer> sentTransfers = transferRepository.findBySender_Id(client.getId()).stream();
        Stream<Transfer> paidReceivedTransfers = transferRepository
                .findByBeneficiary_CinIgnoreCaseAndStatus(client.getCin(), TransferStatus.PAID)
                .stream();

        return Stream.concat(sentTransfers, paidReceivedTransfers)
                .peek(this::refreshExpiration)
                .map(TransferMapper::toDTO)
                .toList();
    }

    @Override
    public List<TransferResponseDTO> getAllByBeneficiaryCin(String beneficiaryCin) {
        return transferRepository
                .findByBeneficiary_CinIgnoreCase(beneficiaryCin)
                .stream()
                .peek(this::refreshExpiration)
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
                .peek(this::refreshExpiration)
                .map(TransferMapper::toDTO)
                .toList();
    }

    private BigDecimal computeBalance(CashRegister cr) {
        BigDecimal balance = cr.getOpeningBalance() != null ? cr.getOpeningBalance() : BigDecimal.ZERO;
        for (CashRegisterMovement m : cr.getMovements()) {
            if (m.getAmount() == null || m.getType() == null) continue;
            if (m.getType() == MouvementType.SENDING) balance = balance.add(m.getAmount());
            else if (m.getType() == MouvementType.PAYOUT) balance = balance.subtract(m.getAmount());
        }
        return balance;
    }

    private void refreshExpiration(Transfer transfer) {
        if (transfer.getStatus() == TransferStatus.PENDING
                && transfer.getExpiredAt() != null
                && LocalDateTime.now().isAfter(transfer.getExpiredAt())) {
            transfer.expire();
        }
    }

    
}
