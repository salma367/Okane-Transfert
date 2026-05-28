package org.example.okanetransfert.repositories;

import org.example.okanetransfert.entities.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {

    Optional<Client> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<Client> findByCin(String cin);

    boolean existsByCin(String cin);

    List<Client> findByStatus(Boolean status);

    List<Client> findByPhone(String phone);

    List<Client> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            String firstName,
            String lastName
    );
}
