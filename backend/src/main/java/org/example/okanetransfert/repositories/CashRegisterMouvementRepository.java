package org.example.okanetransfert.repositories;
import org.example.okanetransfert.entities.CashRegisterMouvement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CashRegisterMouvementRepository extends JpaRepository<CashRegisterMouvement, Long> {
    List<CashRegisterMouvement> findByCashRegisterId(Long cashRegisterId);
}
