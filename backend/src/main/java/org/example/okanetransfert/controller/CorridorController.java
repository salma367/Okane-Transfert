package org.example.okanetransfert.controller;

import org.example.okanetransfert.dto.request.CorridorRequestDTO;
import org.example.okanetransfert.dto.response.CorridorResponseDTO;
import org.example.okanetransfert.service.CorridorService;
import org.springframework.web.bind.annotation.*;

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
            @PathVariable("id") Long id,
            @RequestBody CorridorRequestDTO dto) {
        return corridorService.updateCorridor(id, dto);
    }

    @PatchMapping("/{id}/status")
    public CorridorResponseDTO toggleStatus(
            @PathVariable("id") Long id,
            @RequestBody java.util.Map<String, Boolean> body) {
        return corridorService.toggleActive(id, Boolean.TRUE.equals(body.get("active")));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") Long id) {
        corridorService.deleteCorridor(id);
    }
}