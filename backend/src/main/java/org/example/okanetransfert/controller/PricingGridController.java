package org.example.okanetransfert.controller;


import org.example.okanetransfert.dto.request.PricingGridRequestDTO;
import org.example.okanetransfert.dto.response.PricingGridResponseDTO;
import org.example.okanetransfert.service.PricingGridService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pricing-grids")
public class PricingGridController {

    private final PricingGridService pricingGridService;

    public PricingGridController(PricingGridService pricingGridService) {
        this.pricingGridService = pricingGridService;
    }
    //Create
    @PostMapping
    public PricingGridResponseDTO create(@RequestBody PricingGridRequestDTO dto) {
        return pricingGridService.createPricingGrid(dto);
    }

    //Get by id
    @GetMapping("/{id}")
    public PricingGridResponseDTO getById(@PathVariable Long id) {
        return pricingGridService.getPricingGridById(id);
    }

    // get all pricing grids
    @GetMapping
    public List<PricingGridResponseDTO> getAll() {
        return pricingGridService.getAllPricingGrids();
    }

    //update
    @PutMapping("/{id}")
    public PricingGridResponseDTO update(@PathVariable Long id,
                                      @RequestBody PricingGridRequestDTO dto) {
        return pricingGridService.updatePricingGrids(id, dto);
    }

    //delete
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        pricingGridService.deletePricingGrid(id);
    }
}