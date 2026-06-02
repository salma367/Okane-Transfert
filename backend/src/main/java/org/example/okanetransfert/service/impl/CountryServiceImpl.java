package org.example.okanetransfert.service.impl;

import jakarta.persistence.EntityNotFoundException;
import org.example.okanetransfert.dto.request.CountryRequestDTO;
import org.example.okanetransfert.dto.response.CountryResponseDTO;
import org.example.okanetransfert.entity.Agency;
import org.example.okanetransfert.entity.Country;
import org.example.okanetransfert.mapper.CountryMapper;
import org.example.okanetransfert.repository.AgencyRepository;
import org.example.okanetransfert.repository.CountryRepository;
import org.example.okanetransfert.service.CountryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CountryServiceImpl implements CountryService {

    @Autowired
    private CountryRepository countryRepository;

    @Autowired
    private AgencyRepository agencyRepository;

    @Transactional
    @Override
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
    @Override
    public CountryResponseDTO getById(Long id) {
        Country country = countryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Country not found with id: " + id));
        return CountryMapper.toDTO(country);
    }

    @Transactional(readOnly = true)
    @Override
    public List<CountryResponseDTO> findAll() {
        return countryRepository.findAll().stream()
                .map(CountryMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    @Override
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
    @Override
    public void delete(Long id) {
        if (!countryRepository.existsById(id)) {
            throw new EntityNotFoundException("Country not found with id: " + id);
        }
        countryRepository.deleteById(id);
    }

    @Transactional
    @Override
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
    @Override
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