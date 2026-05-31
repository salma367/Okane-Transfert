package org.example.okanetransfert.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@Entity
@Table(name="journal_audit")
public class JournalAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max=100)
    private String action;

    @NotBlank
    @Size(max=500)
    private String detail;

    @NotNull
    private LocalDateTime timeStamp;


    @ManyToOne
    @JoinColumn(name="transfer_id")
    private Transfer transfer;


    @OneToOne
    @JoinColumn(name="agent_id")
    private Agent performedBy;


    @OneToOne
    @JoinColumn(name="agency_id")
    private Agency agency;


}