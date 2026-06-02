package org.example.okanetransfert.service;

import org.example.okanetransfert.dto.request.CountryRequestDTO;
import org.example.okanetransfert.dto.response.CountryResponseDTO;

import java.util.List;

public interface CountryService {

    CountryResponseDTO create(CountryRequestDTO dto);

    CountryResponseDTO getById(Long id);

    List<CountryResponseDTO> findAll();

    CountryResponseDTO update(Long id, CountryRequestDTO dto);

    void delete(Long id);

    CountryResponseDTO addAgency(Long countryId, Long agencyId);

    CountryResponseDTO removeAgency(Long countryId, Long agencyId);
}