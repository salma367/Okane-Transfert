package org.example.okanetransfert.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dto.request.PricingGridRequestDTO;
import org.example.okanetransfert.dto.response.PricingGridResponseDTO;
import org.example.okanetransfert.service.PricingGridService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/pricing-grids")
@RequiredArgsConstructor
public class AdminPricingGridController {

    private final PricingGridService pricingGridService;

    @PostMapping
    public PricingGridResponseDTO createPricingGrid(
            @Valid @RequestBody PricingGridRequestDTO request
    ) {
        return pricingGridService.createPricingGrid(request);
    }

    @GetMapping
    public List<PricingGridResponseDTO> getAllPricingGrids() {
        return pricingGridService.getAllPricingGrids();
    }

    @GetMapping("/{id}")
    public PricingGridResponseDTO getPricingGridById(
            @PathVariable("id") Long id
    ) {
        return pricingGridService.getPricingGridById(id);
    }

    @PutMapping("/{id}")
    public PricingGridResponseDTO updatePricingGrid(
            @PathVariable("id") Long id,
            @Valid @RequestBody PricingGridRequestDTO request
    ) {
        return pricingGridService.updatePricingGrid(id, request);
    }

    @DeleteMapping("/{id}")
    public void deletePricingGrid(
            @PathVariable("id") Long id
    ) {
        pricingGridService.deletePricingGrid(id);
    }
}
// all tested