package org.example.okanetransfert.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Builder
@Table(name = "countries")
public class Country {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @ToString.Include
    private Long id;

    @Column(nullable = false)
    @NotBlank
    @ToString.Include
    private String name;

    @Column(name = "iso_code",nullable = false, unique = true, length = 3)
    @NotBlank
    @Size(min = 3, max = 3)
    @ToString.Include
    private String isoCode;

    @Column(nullable = false)
    private boolean active;

    @ManyToMany(mappedBy = "countries")
    @ToString.Exclude
    @Builder.Default
    private Set<Agency> agencies = new HashSet<>();
}
