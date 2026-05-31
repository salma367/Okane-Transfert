package org.example.okanetransfert.service.impl;

import org.example.okanetransfert.dto.request.PricingGridRequestDTO;
import org.example.okanetransfert.dto.response.PricingGridResponseDTO;
import org.example.okanetransfert.entities.Corridor;
import org.example.okanetransfert.entities.PricingGrid;
import org.example.okanetransfert.mappers.PricingGridMapper;
import org.example.okanetransfert.repositories.CorridorRepository;
import org.example.okanetransfert.repositories.PricingGridRepository;
import org.example.okanetransfert.service.PricingGridService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

        Corridor corridor = corridorRepository.findById(dto.getCorridorId())
                .orElseThrow(() -> new RuntimeException("Corridor not found"));

        // validation métier simple
        if (dto.getAmountMin() >= dto.getAmountMax()) {
            throw new RuntimeException("amountMin must be < amountMax");
        }

        PricingGrid pricingGrid = PricingGridMapper.toEntity(dto, corridor);

        PricingGrid saved = pricingGridRepository.save(pricingGrid);

        return PricingGridMapper.toDTO(saved);
    }

    // GET BY ID
    @Override
    public PricingGridResponseDTO getPricingGridById(Long id) {

        PricingGrid pricingGrid = pricingGridRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("PricingGrid not found"));

        return PricingGridMapper.toDTO(pricingGrid);
    }

    // GET ALL
    @Override
    public List<PricingGridResponseDTO> getAllPricingGrids() {

        return pricingGridRepository.findAll()
                .stream()
                .map(PricingGridMapper::toDTO)
                .toList();
    }

    // DELETE
    @Override
    public void deletePricingGrid(Long id) {

        if (!pricingGridRepository.existsById(id)) {
            throw new RuntimeException("PricingGrid not found");
        }

        pricingGridRepository.deleteById(id);
    }
}
