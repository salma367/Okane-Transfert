package org.example.okanetransfert.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.math.BigDecimal;
import java.util.HashSet;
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
     * IDs des agents associés à l'agence (optionnel selon ton flow).
     * Si tu ne veux pas le gérer au create/update, tu peux l'enlever.
     * IDs des agents (userId / PK de User), pas agentId métier.
     */
    @Builder.Default
    private Set<Long> agentIds = new HashSet<>();
}