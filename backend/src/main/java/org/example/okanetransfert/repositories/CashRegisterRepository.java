package org.example.okanetransfert.repositories;

import org.example.okanetransfert.entities.CashRegister;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CashRegisterRepository extends JpaRepository<CashRegister,Long> {
}
