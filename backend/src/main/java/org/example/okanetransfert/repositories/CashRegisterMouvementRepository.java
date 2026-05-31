package org.example.okanetransfert.repositories;
import org.example.okanetransfert.entities.CashRegisterMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CashRegisterMouvementRepository extends JpaRepository<CashRegisterMovement, Long> {
    List<CashRegisterMovement> findByCashRegisterId(Long cashRegisterId);
}
