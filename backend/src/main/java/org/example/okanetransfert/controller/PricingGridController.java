package org.example.okanetransfert.controller;


import jakarta.validation.Valid;
import org.example.okanetransfert.dto.request.PricingGridRequestDTO;
import org.example.okanetransfert.dto.response.PricingGridResponseDTO;
import org.example.okanetransfert.service.PricingGridService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pricing-grids")
public class PricingGridController {

    private final PricingGridService pricingGridService;

    public PricingGridController(PricingGridService pricingGridService) {
        this.pricingGridService = pricingGridService;
    }
    //Create
    @PostMapping
    public PricingGridResponseDTO create(@Valid @RequestBody PricingGridRequestDTO dto) {
        return pricingGridService.createPricingGrid(dto);
    }

    //Get by id
    @GetMapping("/{id}")
    public PricingGridResponseDTO getById(@PathVariable("id") Long id) {
        return pricingGridService.getPricingGridById(id);
    }

    // get all pricing grids (optional: filter by corridorId)
    @GetMapping
    public List<PricingGridResponseDTO> getAll(
            @RequestParam(value = "corridorId", required = false) Long corridorId) {
        if (corridorId != null) {
            return pricingGridService.getByCorridorId(corridorId);
        }
        return pricingGridService.getAllPricingGrids();
    }

    //update
    @PutMapping("/{id}")
    public PricingGridResponseDTO update(@PathVariable("id") Long id,
                                      @RequestBody PricingGridRequestDTO dto) {
        return pricingGridService.updatePricingGrid(id, dto);
    }

    // Toggle status
    @PatchMapping("/{id}/status")
    public PricingGridResponseDTO updateStatus(
            @PathVariable("id") Long id,
            @RequestBody Map<String, Boolean> body) {
        boolean active = body.getOrDefault("active", false);
        return pricingGridService.toggleActive(id, active);
    }

    //delete
    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") Long id) {
        pricingGridService.deletePricingGrid(id);
    }
}
