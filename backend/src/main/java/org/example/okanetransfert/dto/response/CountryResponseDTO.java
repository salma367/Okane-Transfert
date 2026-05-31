package org.example.okanetransfert.dto.response;

import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CountryResponseDTO {

    private Long id;
    private String name;
    private String isoCode;
    private boolean active;

    /**
     * Liste des IDs des agences associées.
     * On renvoie seulement les ids pour éviter les cycles ou réponses trop lourdes.
     * Si tu veux plutôt des DTOs d'agence, remplace Set<Long> par Set<AgencyResponseDto>.
     */
    @Builder.Default
    private Set<Long> agencyIds = new HashSet<>();
}