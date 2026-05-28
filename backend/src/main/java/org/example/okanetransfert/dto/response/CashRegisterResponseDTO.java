package org.example.okanetransfert.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CashRegisterResponseDTO {

    private Long id;
    private LocalDate date;
    private BigDecimal openingBalance;
    private BigDecimal closingBalance;
    private boolean closed;

    private AgentResponseDto agent;

    private AgencyResponseDto agency;

    private Set<CashRegisterMouvementResponseDTO> mouvements;
}
