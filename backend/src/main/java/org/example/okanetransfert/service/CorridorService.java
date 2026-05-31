package org.example.okanetransfert.service;

import org.example.okanetransfert.dto.request.CorridorRequestDTO;
import org.example.okanetransfert.dto.response.CorridorResponseDTO;

import java.util.List;

public interface CorridorService {

    CorridorResponseDTO createCorridor(
            CorridorRequestDTO dto);

    CorridorResponseDTO getCorridorById(Long id);

    List<CorridorResponseDTO> getAllCorridors();

    void deleteCorridor(Long id);
}
