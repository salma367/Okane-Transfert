package org.example.okanetransfert.dto.response;

import lombok.*;
import org.example.okanetransfert.dto.JournalAuditDTO;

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
    private Set<Long> agentIds = new HashSet<>();

    // On utilise JournalAuditDTO (et non AgencyAuditResponseDTO)
    private JournalAuditDTO audit;
}