package org.example.okanetransfert.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class AuthTokensResponseDTO {

    private String accessToken;

    private String refreshToken;

    private String tokenType;
}