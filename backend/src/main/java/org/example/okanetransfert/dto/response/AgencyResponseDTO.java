package org.example.okanetransfert.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgencyResponseDTO {

    private Long id;
    private String name;
    private String address;
    private boolean active;
    private BigDecimal dailyLimit;

    @Builder.Default
    private Set<Long> countryIds = new HashSet<>();

    @Builder.Default
    private Set<String> agentCodes = new HashSet<>();

    @Builder.Default
    private Set<CashRegisterResponseDTO> cashRegisters = new HashSet<>();

    // On utilise JournalAuditDTO (et non AgencyAuditResponseDTO)
    private JournalAuditResponseDTO audit;
}
