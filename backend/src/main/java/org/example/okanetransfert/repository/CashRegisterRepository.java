package org.example.okanetransfert.repository;

import org.example.okanetransfert.entity.CashRegister;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CashRegisterRepository extends JpaRepository<CashRegister,Long> {
}
