package org.example.okanetransfert.dto.response;

import lombok.*;


@Data

@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDTO {

    private Long id;
    private String email;
    private String role;
    private String token;
    private String tokenType = "Bearer";

    public LoginResponseDTO(
            Long id,
            String email,
            String role,
            String token
    ) {
        this.id = id;
        this.email = email;
        this.role = role;
        this.token = token;
        this.tokenType = "Bearer";
    }


}