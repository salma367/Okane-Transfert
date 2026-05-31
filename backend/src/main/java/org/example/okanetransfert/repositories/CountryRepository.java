package org.example.okanetransfert.repository;

import org.example.okanetransfert.entities.Country;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CountryRepository extends JpaRepository<Country,Long> {
}
