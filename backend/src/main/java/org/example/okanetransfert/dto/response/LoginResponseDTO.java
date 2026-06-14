package org.example.okanetransfert.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class LoginResponseDTO {

    /*
     * Authenticated user identifier.
     */
    private Long id;

    /*
     * email returned to the frontend.
     * In this project, the email is usually the user's email.
     */
    private String email;

    /*
     * User role used by the frontend to redirect the user
     * to the correct dashboard: ADMIN, AGENT, or CLIENT.
     */
    private String role;

    /*
     * Short-lived JWT access token.
     * This token is sent in the Authorization header:
     * Authorization: Bearer <accessToken>
     */
    private String accessToken;

    private String token;

    /*
     * Long-lived refresh token.
     * This token is used only to request a new access token
     * when the access token expires.
     */
    private String refreshToken;

    /*
     * Token type used by the frontend.
     * Usually always "Bearer".
     */
    private String tokenType;
}