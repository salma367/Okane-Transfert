package org.example.okanetransfert.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "currencies")
public class Currency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @NotBlank(message = "Le code devise est obligatoire")
    @Size(min = 3, max = 3, message = "Le code devise doit contenir 3 caracteres")
    @Column(nullable = false, unique = true, length = 3)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private boolean active;

    @PrePersist
    @PreUpdate
    private void normalizeCode() {
        if (code != null) {
            code = code.toLowerCase();
        }
    }
}
