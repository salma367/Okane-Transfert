
package org.example.okanetransfert.service;

import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dto.request.CashRegisterMouvementRequestDTO;
import org.example.okanetransfert.dto.response.CashRegisterMouvementResponseDTO;
import org.example.okanetransfert.entities.CashRegister;
import org.example.okanetransfert.entities.CashRegisterMouvement;
import org.example.okanetransfert.mappers.CashRegisterMouvementMapper;
import org.example.okanetransfert.repositories.CashRegisterMouvementRepository;
import org.example.okanetransfert.repositories.CashRegisterRepository;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CashRegisterMouvementService {

    private final CashRegisterMouvementRepository mouvementRepository;
    private final CashRegisterRepository cashRegisterRepository;

    @Transactional
    public CashRegisterMouvementResponseDTO add(CashRegisterMouvementRequestDTO request) {
        // findById est annotée @Lock(PESSIMISTIC_WRITE) dans le repository
        CashRegister cashRegister = cashRegisterRepository.findById(request.getCashRegisterId())
                .orElseThrow(() -> new RuntimeException("CashRegister not found with id: " + request.getCashRegisterId()));

        if (cashRegister.isClosed()) {
            throw new RuntimeException("Cannot add mouvement to a closed CashRegister");
        }

        CashRegisterMouvement entity = CashRegisterMouvementMapper.toEntity(request, cashRegister);
        // s'assurer que la relation est persistée correctement
        CashRegisterMouvement saved = mouvementRepository.save(entity);
        return CashRegisterMouvementMapper.toDTO(saved);
    }

    public List<CashRegisterMouvementResponseDTO> getByCashRegisterId(Long cashRegisterId) {
        if (!cashRegisterRepository.existsById(cashRegisterId)) {
            throw new RuntimeException("CashRegister not found with id: " + cashRegisterId);
        }

        return mouvementRepository.findByCashRegisterId(cashRegisterId)
                .stream()
                .map(CashRegisterMouvementMapper::toDTO)
                .collect(Collectors.toList());
    }

    public CashRegisterMouvementResponseDTO getById(Long id) {
        CashRegisterMouvement entity = mouvementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mouvement not found with id: " + id));
        return CashRegisterMouvementMapper.toDTO(entity);
    }

    @Transactional
    public void delete(Long id) {
        CashRegisterMouvement entity = mouvementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mouvement not found with id: " + id));

        // recharger la caisse avec verrou pessimiste pour vérifier l'état de fermeture de façon sûre
        CashRegister cashRegister = cashRegisterRepository.findById(entity.getCashRegister().getId())
                .orElseThrow(() -> new RuntimeException("CashRegister not found"));

        if (cashRegister.isClosed()) {
            throw new RuntimeException("Cannot delete mouvement from a closed CashRegister");
        }

        mouvementRepository.delete(entity);
    }
}
