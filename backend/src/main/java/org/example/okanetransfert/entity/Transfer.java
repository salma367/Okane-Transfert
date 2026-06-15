package org.example.okanetransfert.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;
import org.example.okanetransfert.enums.PayoutMethod;
import org.example.okanetransfert.enums.TransferStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Builder
@Table(name="transfers")
public class Transfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String payoutCode;

    @Column(nullable = false)
    @Positive
    private double sentAmount;

    @ManyToOne
    @JoinColumn(name = "sending_currency_id")
    private Currency sendingCurrency;

    @Column(nullable = false)
    @Positive
    private double receivedAmount;

    @ManyToOne
    @JoinColumn(name = "received_currency_id")
    private Currency receivedCurrency;

    @Column(nullable = false)
    @PositiveOrZero
    private double cost;

    @NotNull
    @Enumerated(EnumType.STRING)
    private TransferStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime expiredAt;

    private LocalDateTime paidAt;

    @NotNull
    @Enumerated(EnumType.STRING)
    private PayoutMethod payoutMethod;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "sender_id")
    private Client sender;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "beneficiary_id")
    private Client beneficiary;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "agent_id")
    private Agent agent;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "pricing_grid_id")
    private PricingGrid pricingGrid;

    //A enelver apres verification durant le meet
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "charge_response_id")
    private ChargeResponse chargeResponse;

    @Column(nullable = false)
    private double appliedRate;

    @OneToMany(mappedBy="transfer", cascade=CascadeType.ALL)
    private List<Notification> notifications;

    @OneToMany(mappedBy="transfer", cascade=CascadeType.ALL)
    private List<JournalAudit> audits;

    @OneToMany(mappedBy = "transfer", cascade = CascadeType.ALL)
    private List<CashRegisterMovement> cashRegisterMovements;


    public void pay() {
        this.status = TransferStatus.PAID;
        this.paidAt = LocalDateTime.now();
    }

    public void cancel() {
        this.status = TransferStatus.CANCELED;
    }

    public void generatePayoutCode() {
        this.payoutCode = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 8)
                .toUpperCase();
    }

    public void expire() {
        this.status = TransferStatus.EXPIRED;
    }

    @PrePersist
    public void init() {

        this.createdAt = LocalDateTime.now();

        if (this.expiredAt == null) {
            this.expiredAt = this.createdAt.plusMonths(1);
        }

        if (this.status == null) {
            this.status = TransferStatus.PENDING;
        }

        if (this.payoutCode == null || this.payoutCode.isEmpty()) {
            generatePayoutCode();
        }
    }
}
