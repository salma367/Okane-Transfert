package org.example.okanetransfert.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter

public class UserResponseDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private Boolean status;
    private String role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
