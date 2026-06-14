package org.example.okanetransfert.controller;

import org.example.okanetransfert.dto.request.CorridorRequestDTO;
import org.example.okanetransfert.dto.request.StatusUpdateRequest;
import org.example.okanetransfert.dto.response.CorridorResponseDTO;
import org.example.okanetransfert.service.CorridorService;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/corridors")
public class CorridorController {

    private final CorridorService corridorService;

    public CorridorController(CorridorService corridorService) {
        this.corridorService = corridorService;
    }

    @PostMapping
    public CorridorResponseDTO create(@RequestBody CorridorRequestDTO dto) {
        return corridorService.createCorridor(dto);
    }

    @GetMapping("/{id}")
    public CorridorResponseDTO getById(@PathVariable("id") Long id) {
        return corridorService.getCorridorById(id);
    }

    @GetMapping
    public List<CorridorResponseDTO> getAll() {
        return corridorService.getAllCorridors();
    }

    @PutMapping("/{id}")
    public CorridorResponseDTO update(
            @PathVariable Long id,
            @Valid @RequestBody CorridorRequestDTO dto) {
        return corridorService.updateCorridor(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") Long id) {
        corridorService.deleteCorridor(id);
    }

    @PatchMapping("/{id}/status")
    public CorridorResponseDTO updateStatus(
            @PathVariable("id") Long id,
            @RequestBody StatusUpdateRequest dto) {
        return corridorService.toggleActive(id, dto.getActive());
    }
}
