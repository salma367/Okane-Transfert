package org.example.okanetransfert.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AuthTokensResponseDTO {

    /*
     * Old frontend compatibility.
     */
    private String token;

    /*
     * New clear name for the short-lived JWT access token.
     */
    private String accessToken;

    private String refreshToken;

    private String tokenType;

    public AuthTokensResponseDTO(
            String accessToken,
            String refreshToken,
            String tokenType
    ) {
        /*
         * Both fields contain the same JWT.
         */
        this.token = accessToken;
        this.accessToken = accessToken;

        this.refreshToken = refreshToken;
        this.tokenType = tokenType;
    }
}