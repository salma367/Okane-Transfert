package org.example.okanetransfert.controller;

import jakarta.validation.Valid;
import org.example.okanetransfert.dto.request.CountryRequestDTO;
import org.example.okanetransfert.dto.response.CountryResponseDTO;
import org.example.okanetransfert.service.CountryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/countries")
@CrossOrigin(origins = "*")
public class CountryController {

    @Autowired
    private CountryService countryService;

    /**
     * Créer un nouveau pays
     */
    @PostMapping
    public ResponseEntity<CountryResponseDTO> create(@Valid @RequestBody CountryRequestDTO dto) {
        CountryResponseDTO response = countryService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Récupérer tous les pays
     */
    @GetMapping
    public ResponseEntity<List<CountryResponseDTO>> findAll() {
        List<CountryResponseDTO> countries = countryService.findAll();
        return ResponseEntity.ok(countries);
    }

    /**
     * Récupérer un pays par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<CountryResponseDTO> getById(@PathVariable("id") Long id) {
        CountryResponseDTO country = countryService.getById(id);
        return ResponseEntity.ok(country);
    }

    /**
     * Mettre à jour un pays
     */
    @PutMapping("/{id}")
    public ResponseEntity<CountryResponseDTO> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody CountryRequestDTO dto) {
        CountryResponseDTO response = countryService.update(id, dto);
        return ResponseEntity.ok(response);
    }

    /**
     * Supprimer un pays
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        countryService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Ajouter une agence à un pays
     */
    @PostMapping("/{countryId}/agencies/{agencyId}")
    public ResponseEntity<CountryResponseDTO> addAgency(
            @PathVariable("countryId") Long countryId,
            @PathVariable("agencyId") Long agencyId) {
        CountryResponseDTO response = countryService.addAgency(countryId, agencyId);
        return ResponseEntity.ok(response);
    }

    /**
     * Retirer une agence d'un pays
     */
    @DeleteMapping("/{countryId}/agencies/{agencyId}")
    public ResponseEntity<CountryResponseDTO> removeAgency(
            @PathVariable("countryId") Long countryId,
            @PathVariable("agencyId") Long agencyId) {
        CountryResponseDTO response = countryService.removeAgency(countryId, agencyId);
        return ResponseEntity.ok(response);
    }
}