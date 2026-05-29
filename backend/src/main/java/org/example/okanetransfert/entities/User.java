package org.example.okanetransfert.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import org.example.okanetransfert.enums.RoleUser;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name="users")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String phoneNumber;
    private Boolean status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private RoleUser role;

}
