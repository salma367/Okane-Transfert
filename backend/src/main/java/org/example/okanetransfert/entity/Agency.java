package org.example.okanetransfert.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Table(name = "agencies")
public class Agency {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @ToString.Include
    private Long id;

    @Column(nullable = false)
    @NotBlank
    @ToString.Include
    private String name;

    @Column(nullable = false)
    @NotBlank
    private String address;

    @OneToOne(mappedBy="agency")
    private JournalAudit audit;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "agency_country",
            joinColumns = @JoinColumn(name = "agency_id"),
            inverseJoinColumns = @JoinColumn(name = "country_id")
    )
    @ToString.Exclude
    @Builder.Default
    private Set<Country> countries = new HashSet<>();

    @Column(nullable = false)
    private boolean active;

    @Column(name = "daily_limit",nullable = false, precision = 19, scale=2)
    @NotNull
    @PositiveOrZero
    private BigDecimal dailyLimit;

    @OneToMany(mappedBy = "agency", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    @Builder.Default
    private Set<Agent> agents = new HashSet<>();

    @OneToMany(mappedBy = "agency", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    @Builder.Default
    private Set<CashRegister> cashRegisters = new HashSet<>();
}
