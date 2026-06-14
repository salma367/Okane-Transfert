package org.example.okanetransfert.service.impl;

import org.example.okanetransfert.dto.request.PricingGridRequestDTO;
import org.example.okanetransfert.dto.response.PricingGridResponseDTO;
import org.example.okanetransfert.entity.Corridor;
import org.example.okanetransfert.entity.PricingGrid;
import org.example.okanetransfert.mapper.PricingGridMapper;
import org.example.okanetransfert.repository.CorridorRepository;
import org.example.okanetransfert.repository.PricingGridRepository;
import org.example.okanetransfert.service.PricingGridService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class PricingGridServiceImpl implements PricingGridService {

    private final PricingGridRepository pricingGridRepository;
    private final CorridorRepository corridorRepository;

    public PricingGridServiceImpl(PricingGridRepository pricingGridRepository,
                                  CorridorRepository corridorRepository) {
        this.pricingGridRepository = pricingGridRepository;
        this.corridorRepository = corridorRepository;
    }

    // CREATE
    @Override
    public PricingGridResponseDTO createPricingGrid(PricingGridRequestDTO dto) {

        if (dto.getCorridorId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "L'identifiant du corridor est obligatoire");
        }

        Corridor corridor = corridorRepository.findById(dto.getCorridorId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Corridor introuvable"));

        if (dto.getAmountMin() == null || dto.getAmountMax() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Les montants min et max sont obligatoires");
        }

        if (dto.getAmountMin() < 0 || dto.getAmountMax() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Les montants ne peuvent pas être négatifs");
        }

        if (dto.getAmountMin() >= dto.getAmountMax()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le montant minimum ne peut pas être supérieur ou égal au montant maximum.");
        }

        // Check for duplicate entry (exact same interval)
        List<PricingGrid> existingGrids = pricingGridRepository.findByCorridorIdOrderByAmountMinAsc(dto.getCorridorId());
        
        // Check for exact duplicates
        boolean isDuplicate = existingGrids.stream().anyMatch(pg -> 
            pg.getAmountMin() == dto.getAmountMin() && pg.getAmountMax() == dto.getAmountMax());
        if (isDuplicate) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cette tranche existe déjà pour ce corridor.");
        }

        // Strict consecutiveness: new minAmount must be > last maxAmount
        if (!existingGrids.isEmpty()) {
            double lastMaxAmount = pricingGridRepository.findMaxAmountMaxByCorridorId(dto.getCorridorId());
            if (dto.getAmountMin() <= lastMaxAmount) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Le montant minimum doit être strictement supérieur au dernier montant maximum existant (" 
                        + (int)lastMaxAmount + ").");
            }
        }

        // Check for overlapping intervals
        List<PricingGrid> overlapping = pricingGridRepository.findOverlapping(
                corridor, dto.getAmountMin(), dto.getAmountMax());
        if (!overlapping.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Un chevauchement d'intervalles n'est pas autorisé dans ce corridor.");
        }

        PricingGrid pricingGrid = PricingGridMapper.toEntity(dto, corridor);

        PricingGrid saved = pricingGridRepository.save(pricingGrid);

        return PricingGridMapper.toDTO(saved);
    }

    // GET BY ID
    @Override
    public PricingGridResponseDTO getPricingGridById(Long id) {
        PricingGrid pricingGrid = pricingGridRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Grille tarifaire introuvable"));
        return PricingGridMapper.toDTO(pricingGrid);
    }

    // GET ALL — sorted by amountMin ascending
    @Override
    public List<PricingGridResponseDTO> getAllPricingGrids() {
        return pricingGridRepository.findAll()
                .stream()
                .sorted((a, b) -> Double.compare(a.getAmountMin(), b.getAmountMin()))
                .map(PricingGridMapper::toDTO)
                .toList();
    }

    // GET BY CORRIDOR — sorted by amountMin ascending
    public List<PricingGridResponseDTO> getByCorridorId(Long corridorId) {
        return pricingGridRepository.findByCorridorIdOrderByAmountMinAsc(corridorId)
                .stream()
                .map(PricingGridMapper::toDTO)
                .toList();
    }

    // Update
    @Override
    public PricingGridResponseDTO updatePricingGrid(Long id, PricingGridRequestDTO dto) {

        PricingGrid pricingGrid = pricingGridRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Grille tarifaire introuvable"));

        double amountMin = dto.getAmountMin() != null ? dto.getAmountMin() : pricingGrid.getAmountMin();
        double amountMax = dto.getAmountMax() != null ? dto.getAmountMax() : pricingGrid.getAmountMax();

        if (amountMin < 0 || amountMax < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Les montants ne peuvent pas être négatifs");
        }

        if (amountMin >= amountMax) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le montant min doit être inférieur au montant max");
        }

        // Check for overlapping intervals (excluding current grid)
        List<PricingGrid> overlapping = pricingGridRepository.findOverlapping(
                pricingGrid.getCorridor(), amountMin, amountMax);
        overlapping = overlapping.stream().filter(p -> p.getId() != id).toList();
        if (!overlapping.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Une grille tarifaire existe déjà avec un intervalle qui se chevauche dans ce corridor");
        }

        pricingGrid.setAmountMin(amountMin);
        pricingGrid.setAmountMax(amountMax);

        if (dto.getPercentageFee() != null) {
            pricingGrid.setPercentageFee(dto.getPercentageFee());
        }

        PricingGrid updated = pricingGridRepository.save(pricingGrid);

        return PricingGridMapper.toDTO(updated);
    }

    // TOGGLE ACTIVE
    @Override
    public PricingGridResponseDTO toggleActive(Long id, boolean active) {
        PricingGrid pricingGrid = pricingGridRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Grille tarifaire introuvable"));
        pricingGrid.setActive(active);
        PricingGrid saved = pricingGridRepository.save(pricingGrid);
        return PricingGridMapper.toDTO(saved);
    }

    // DELETE
    @Override
    public void deletePricingGrid(Long id) {
        if (!pricingGridRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Grille tarifaire introuvable");
        }
        pricingGridRepository.deleteById(id);
    }
}