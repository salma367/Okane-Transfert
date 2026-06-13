package org.example.okanetransfert.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dto.request.CashRegisterMouvementRequestDTO;
import org.example.okanetransfert.dto.response.CashRegisterMouvementResponseDTO;
import org.example.okanetransfert.entity.CashRegister;
import org.example.okanetransfert.entity.CashRegisterMovement;
import org.example.okanetransfert.mapper.CashRegisterMovementMapper;
import org.example.okanetransfert.repository.CashRegisterMouvementRepository;
import org.example.okanetransfert.repository.CashRegisterRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CashRegisterMovementService {

    private final CashRegisterMouvementRepository mouvementRepository;
    private final CashRegisterRepository cashRegisterRepository;

    @Transactional
    public CashRegisterMouvementResponseDTO add(CashRegisterMouvementRequestDTO request) {

        // 1. Vérifier existence caisse
        CashRegister cashRegister = cashRegisterRepository.findById(request.getCashRegisterId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "CashRegister not found with id: " + request.getCashRegisterId()
                ));

        // 2. Vérifier état caisse
        if (cashRegister.isClosed()) {
            throw new IllegalStateException("Cannot add movement to a closed CashRegister");
        }

        // 3. Validation montant
        if (request.getAmount() == null || request.getAmount().doubleValue() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0");
        }

        // 4. Création entité
        CashRegisterMovement entity =
                CashRegisterMovementMapper.toEntity(request, cashRegister);

        // 5. Sauvegarde
        CashRegisterMovement saved = mouvementRepository.save(entity);

        // 6. Retour DTO
        return CashRegisterMovementMapper.toDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<CashRegisterMouvementResponseDTO> getByCashRegisterId(Long cashRegisterId) {

        if (!cashRegisterRepository.existsById(cashRegisterId)) {
            throw new EntityNotFoundException("CashRegister not found with id: " + cashRegisterId);
        }

        return mouvementRepository.findByCashRegisterId(cashRegisterId)
                .stream()
                .map(CashRegisterMovementMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CashRegisterMouvementResponseDTO getById(Long id) {

        CashRegisterMovement entity = mouvementRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Movement not found with id: " + id));

        return CashRegisterMovementMapper.toDTO(entity);
    }

    @Transactional
    public void delete(Long id) {

        CashRegisterMovement entity = mouvementRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Movement not found with id: " + id));

        CashRegister cashRegister = cashRegisterRepository.findById(entity.getCashRegister().getId())
                .orElseThrow(() -> new EntityNotFoundException("CashRegister not found"));

        if (cashRegister.isClosed()) {
            throw new IllegalStateException("Cannot delete movement from a closed CashRegister");
        }

        mouvementRepository.delete(entity);
    }
}