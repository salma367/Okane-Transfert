package org.example.okanetransfert.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CountryRequestDTO {

    @NotBlank(message = "Country name is required")
    private String name;

    @NotBlank(message = "ISO code is required")
    @Size(min = 3, max = 3, message = "ISO code must be exactly 3 characters")
    private String isoCode;

    @NotNull(message = "Active flag is required")
    private Boolean active;
}