package org.example.okanetransfert.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgencyRequestDTO {

    @NotBlank(message = "Agency name is required")
    private String name;

    @NotBlank(message = "Agency address is required")
    private String address;

    @NotNull(message = "Active flag is required")
    private Boolean active;

    @NotNull(message = "Daily limit is required")
    @PositiveOrZero(message = "Daily limit must be positive or zero")
    private BigDecimal dailyLimit;

    /**
     * IDs des pays associés à l'agence.
     */
    @Builder.Default
    private Set<Long> countryIds = new HashSet<>();

    /**
     * Codes des agents associés à l'agence (optionnel selon ton flow).
     * Utilise agentCode comme identifiant fonctionnel du worker.
     */
    @Builder.Default
    private Set<String> agentCodes = new HashSet<>();

    @PositiveOrZero(message = "Cash register count must be positive or zero")
    private Integer cashRegisterCount;

    @Builder.Default
    private List<CashRegisterAssignmentRequestDTO> cashRegisters = new ArrayList<>();
}
