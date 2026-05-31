package org.example.okanetransfert.service;

import jakarta.persistence.EntityNotFoundException;
import org.example.okanetransfert.dto.request.CountryRequestDTO;
import org.example.okanetransfert.dto.response.CountryResponseDTO;
import org.example.okanetransfert.entities.Agency;
import org.example.okanetransfert.entities.Country;
import org.example.okanetransfert.mappers.CountryMapper;
import org.example.okanetransfert.repositories.AgencyRepository;
import org.example.okanetransfert.repositories.CountryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CountryService {

    @Autowired
    private CountryRepository countryRepository;

    @Autowired
    private AgencyRepository agencyRepository;

    @Transactional
    public CountryResponseDTO create(CountryRequestDTO dto) {
        String normalizedIsoCode = normalizeIsoCode(dto.getIsoCode());

        if (countryRepository.existsByIsoCode(normalizedIsoCode)) {
            throw new IllegalStateException("Country with ISO code '" + normalizedIsoCode + "' already exists");
        }

        Country country = CountryMapper.toEntity(dto);
        country.setIsoCode(normalizedIsoCode);

        Country saved = countryRepository.save(country);
        return CountryMapper.toDTO(saved);
    }

    @Transactional(readOnly = true)
    public CountryResponseDTO getById(Long id) {
        Country country = countryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Country not found with id: " + id));
        return CountryMapper.toDTO(country);
    }

    @Transactional(readOnly = true)
    public List<CountryResponseDTO> findAll() {
        return countryRepository.findAll().stream()
                .map(CountryMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public CountryResponseDTO update(Long id, CountryRequestDTO dto) {
        Country existing = countryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Country not found with id: " + id));

        String normalizedIsoCode = normalizeIsoCode(dto.getIsoCode());

        if (countryRepository.existsByIsoCodeAndIdNot(normalizedIsoCode, id)) {
            throw new IllegalStateException("Country with ISO code '" + normalizedIsoCode + "' already exists");
        }

        existing.setName(dto.getName().trim());
        existing.setIsoCode(normalizedIsoCode);
        existing.setActive(dto.getActive() != null ? dto.getActive() : existing.isActive());

        Country saved = countryRepository.save(existing);
        return CountryMapper.toDTO(saved);
    }

    @Transactional
    public void delete(Long id) {
        if (!countryRepository.existsById(id)) {
            throw new EntityNotFoundException("Country not found with id: " + id);
        }
        countryRepository.deleteById(id);
    }

    @Transactional
    public CountryResponseDTO addAgency(Long countryId, Long agencyId) {
        Country country = countryRepository.findById(countryId)
                .orElseThrow(() -> new EntityNotFoundException("Country not found with id: " + countryId));
        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new EntityNotFoundException("Agency not found with id: " + agencyId));

        country.getAgencies().add(agency);
        agency.getCountries().add(country);

        Country saved = countryRepository.save(country);
        return CountryMapper.toDTO(saved);
    }

    @Transactional
    public CountryResponseDTO removeAgency(Long countryId, Long agencyId) {
        Country country = countryRepository.findById(countryId)
                .orElseThrow(() -> new EntityNotFoundException("Country not found with id: " + countryId));
        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new EntityNotFoundException("Agency not found with id: " + agencyId));

        country.getAgencies().remove(agency);
        agency.getCountries().remove(country);

        Country saved = countryRepository.save(country);
        return CountryMapper.toDTO(saved);
    }

    private String normalizeIsoCode(String isoCode) {
        if (isoCode == null) {
            return null;
        }
        return isoCode.trim().toUpperCase();
    }
}