package org.example.okanetransfert.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.okanetransfert.enums.NotificationChannel;
import org.example.okanetransfert.enums.NotificationType;
import java.time.LocalDateTime;

@Entity
@Table(name="notifications")

@Getter
@Setter
@NoArgsConstructor

public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime sentAt;

    @Enumerated(EnumType.STRING)
    private NotificationChannel channel;

    @Enumerated(EnumType.STRING)
    private NotificationType type;

    @Column(length=500)
    private String message;

    // plusieurs notifications -> un transfert
    @ManyToOne
    @JoinColumn(name="transfer_id")
    private Transfer transfer;

    public void send(){

        this.sentAt = LocalDateTime.now();

        switch(channel){

            case SMS:
                System.out.println(
                        "SMS envoyé : "
                                + message
                );
                break;

            case EMAIL:
                System.out.println(
                        "Email envoyé : "
                                + message
                );
                break;

            default:
                throw new RuntimeException(
                        "Canal non supporté"
                );
        }

    }

}
