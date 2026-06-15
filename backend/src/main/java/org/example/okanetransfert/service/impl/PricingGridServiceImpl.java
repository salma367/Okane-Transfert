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

    @Override
    public PricingGridResponseDTO createPricingGrid(PricingGridRequestDTO dto) {

        if (dto.getCorridorId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'identifiant du corridor est obligatoire");
        }

        Corridor corridor = corridorRepository.findById(dto.getCorridorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Corridor introuvable"));

        if (dto.getAmountMin() == null || dto.getAmountMax() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Les montants min et max sont obligatoires");
        }

        if (dto.getAmountMin() < 0 || dto.getAmountMax() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Les montants ne peuvent pas être négatifs");
        }

        if (dto.getAmountMin() >= dto.getAmountMax()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le montant minimum ne peut pas être supérieur ou égal au montant maximum.");
        }

        List<PricingGrid> existingGrids = pricingGridRepository.findByCorridorIdOrderByAmountMinAsc(dto.getCorridorId());

        boolean isDuplicate = existingGrids.stream().anyMatch(pg ->
                pg.getAmountMin() == dto.getAmountMin() && pg.getAmountMax() == dto.getAmountMax());
        if (isDuplicate) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette tranche existe déjà pour ce corridor.");
        }

        if (!existingGrids.isEmpty()) {
            double lastMaxAmount = pricingGridRepository.findMaxAmountMaxByCorridorId(dto.getCorridorId());
            if (dto.getAmountMin() <= lastMaxAmount) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Le montant minimum doit être strictement supérieur au dernier montant maximum existant ("
                        + (int) lastMaxAmount + ").");
            }
        }

        List<PricingGrid> overlapping = pricingGridRepository.findOverlapping(corridor, dto.getAmountMin(), dto.getAmountMax());
        if (!overlapping.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un chevauchement d'intervalles n'est pas autorisé dans ce corridor.");
        }

        PricingGrid saved = pricingGridRepository.save(PricingGridMapper.toEntity(dto, corridor));
        return PricingGridMapper.toDTO(saved);
    }

    @Override
    public PricingGridResponseDTO getPricingGridById(Long id) {
        PricingGrid pg = pricingGridRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Grille tarifaire introuvable"));
        return PricingGridMapper.toDTO(pg);
    }

    @Override
    public List<PricingGridResponseDTO> getAllPricingGrids() {
        return pricingGridRepository.findAll()
                .stream()
                .sorted((a, b) -> Double.compare(a.getAmountMin(), b.getAmountMin()))
                .map(PricingGridMapper::toDTO)
                .toList();
    }

    @Override
    public List<PricingGridResponseDTO> getByCorridorId(Long corridorId) {
        return pricingGridRepository.findByCorridorIdOrderByAmountMinAsc(corridorId)
                .stream()
                .map(PricingGridMapper::toDTO)
                .toList();
    }

    @Override
    public PricingGridResponseDTO updatePricingGrid(Long id, PricingGridRequestDTO dto) {

        PricingGrid pg = pricingGridRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Grille tarifaire introuvable"));

        double amountMin = dto.getAmountMin() != null ? dto.getAmountMin() : pg.getAmountMin();
        double amountMax = dto.getAmountMax() != null ? dto.getAmountMax() : pg.getAmountMax();

        if (amountMin < 0 || amountMax < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Les montants ne peuvent pas être négatifs");
        }

        if (amountMin >= amountMax) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le montant min doit être inférieur au montant max");
        }

        List<PricingGrid> overlapping = pricingGridRepository.findOverlapping(pg.getCorridor(), amountMin, amountMax)
                .stream().filter(p -> p.getId() != id).toList();
        if (!overlapping.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Une grille tarifaire existe déjà avec un intervalle qui se chevauche dans ce corridor");
        }

        pg.setAmountMin(amountMin);
        pg.setAmountMax(amountMax);
        if (dto.getPercentageFee() != null) pg.setPercentageFee(dto.getPercentageFee());

        return PricingGridMapper.toDTO(pricingGridRepository.save(pg));
    }

    @Override
    public PricingGridResponseDTO toggleActive(Long id, boolean active) {
        PricingGrid pg = pricingGridRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Grille tarifaire introuvable"));
        pg.setActive(active);
        return PricingGridMapper.toDTO(pricingGridRepository.save(pg));
    }

    @Override
    public void deletePricingGrid(Long id) {
        if (!pricingGridRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Grille tarifaire introuvable");
        }
        pricingGridRepository.deleteById(id);
    }
}
