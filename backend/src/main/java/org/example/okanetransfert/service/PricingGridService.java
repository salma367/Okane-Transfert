package org.example.okanetransfert.service;

import org.example.okanetransfert.dto.request.PricingGridRequestDTO;
import org.example.okanetransfert.dto.response.PricingGridResponseDTO;

import java.util.List;

public interface PricingGridService {

    PricingGridResponseDTO createPricingGrid(
            PricingGridRequestDTO dto);

    PricingGridResponseDTO getPricingGridById(Long id);

    List<PricingGridResponseDTO> getAllPricingGrids();

    List<PricingGridResponseDTO> getByCorridorId(Long corridorId);

    PricingGridResponseDTO updatePricingGrid(Long id, PricingGridRequestDTO dto);

    PricingGridResponseDTO toggleActive(Long id, boolean active);

    void deletePricingGrid(Long id);
}
