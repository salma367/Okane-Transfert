package org.example.okanetransfert.service;

import org.example.okanetransfert.dto.request.PricingGridRequestDTO;
import org.example.okanetransfert.dto.response.PricingGridResponseDTO;

import java.util.List;

public interface PricingGridService {

    PricingGridResponseDTO createPricingGrid(
            PricingGridRequestDTO dto);

    PricingGridResponseDTO getPricingGridById(Long id);

    List<PricingGridResponseDTO> getAllPricingGrids();

    PricingGridResponseDTO updatePricingGrid(Long id, PricingGridRequestDTO dto);

    void deletePricingGrid(Long id);
}
