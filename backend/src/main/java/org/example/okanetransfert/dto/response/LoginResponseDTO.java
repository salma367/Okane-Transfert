package org.example.okanetransfert.dto.response;

import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor


public class LoginResponseDTO {
    private Long id;
    private String email;
    private String role;
    private String token;
}
