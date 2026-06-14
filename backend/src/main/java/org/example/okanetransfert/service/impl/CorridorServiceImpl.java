package org.example.okanetransfert.service.impl;

import org.example.okanetransfert.dto.request.CorridorRequestDTO;
import org.example.okanetransfert.dto.response.CorridorResponseDTO;
import org.example.okanetransfert.entity.Country;
import org.example.okanetransfert.entity.Corridor;
import org.example.okanetransfert.mapper.CorridorMapper;
import org.example.okanetransfert.repository.CountryRepository;
import org.example.okanetransfert.repository.CorridorRepository;
import org.example.okanetransfert.service.CorridorService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class CorridorServiceImpl implements CorridorService {

    private final CorridorRepository corridorRepository;
    private final CountryRepository countryRepository;

    public CorridorServiceImpl(CorridorRepository corridorRepository,
                               CountryRepository countryRepository) {
        this.corridorRepository = corridorRepository;
        this.countryRepository = countryRepository;
    }

    // CREATE
    @Override
    public CorridorResponseDTO createCorridor(CorridorRequestDTO dto) {

        Country source = countryRepository.findById(dto.getSourceCountryId())
                .orElseThrow(() -> new RuntimeException("Source country not found"));

        Country destination = countryRepository.findById(dto.getDestinationCountryId())
                .orElseThrow(() -> new RuntimeException("Destination country not found"));

        if (source.getId().equals(destination.getId())) {
            throw new RuntimeException("Source and destination cannot be the same");
        }

        Corridor corridor = CorridorMapper.toEntity(dto, source, destination);

        Corridor saved = corridorRepository.save(corridor);

        return CorridorMapper.toDTO(saved);
    }

    // GET BY ID
    @Override
    public CorridorResponseDTO getCorridorById(Long id) {

        Corridor corridor = corridorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Corridor not found"));

        return CorridorMapper.toDTO(corridor);
    }

    // GET ALL
    @Override
    public List<CorridorResponseDTO> getAllCorridors() {

        return corridorRepository.findAll()
                .stream()
                .map(CorridorMapper::toDTO)
                .toList();
    }

    // Désactiver (utile même si pas dans interface initiale)
    @Override
    public CorridorResponseDTO toggleActive(Long id, boolean active) {

        Corridor corridor = corridorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Corridor introuvable"));

        corridor.setActive(active);

        Corridor saved = corridorRepository.save(corridor);

        return CorridorMapper.toDTO(saved);
    }
}
