package org.example.okanetransfert.service.impl;

import org.example.okanetransfert.dto.request.PricingGridRequestDTO;
import org.example.okanetransfert.dto.response.PricingGridResponseDTO;
import org.example.okanetransfert.entity.Client;
import org.example.okanetransfert.entity.Corridor;
import org.example.okanetransfert.entity.PricingGrid;
import org.example.okanetransfert.mapper.PricingGridMapper;
import org.example.okanetransfert.repository.CorridorRepository;
import org.example.okanetransfert.repository.PricingGridRepository;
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

    @Override

    public PricingGridResponseDTO updatePricingGrid(Long id, PricingGridRequestDTO request) {

        PricingGrid pricingGrid = findPricingGridOrThrow(id);

        if (request.getAmountMin() >= request.getAmountMax()) {
            throw new RuntimeException("amountMin must be less than amountMax");
        }

        Corridor corridor = corridorRepository.findById(request.getCorridorId())
                .orElseThrow(() -> new RuntimeException("Corridor not found"));

        pricingGrid.setCorridor(corridor);
        pricingGrid.setAmountMin(request.getAmountMin());
        pricingGrid.setAmountMax(request.getAmountMax());
        pricingGrid.setFixedCost(request.getFixedCost());
        pricingGrid.setPercentageFee(request.getPercentageFee());
        pricingGrid.setAgencyShare(request.getAgencyShare());

        PricingGrid saved = pricingGridRepository.save(pricingGrid);

        return PricingGridMapper.toDTO(saved);
    }


    // DELETE
    @Override
    public void deletePricingGrid(Long id) {

        if (!pricingGridRepository.existsById(id)) {
            throw new RuntimeException("PricingGrid not found");
        }

        pricingGridRepository.deleteById(id);
    }
    private PricingGrid findPricingGridOrThrow(Long id) {
        return pricingGridRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pricing Grid not found with id: " + id));
    }
}
