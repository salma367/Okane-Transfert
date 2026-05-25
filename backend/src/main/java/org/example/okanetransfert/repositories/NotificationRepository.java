package org.example.okanetransfert.repositories;

import org.example.okanetransfert.entities.Notification;
import org.example.okanetransfert.enums.NotificationChannel;
import org.example.okanetransfert.enums.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification,Long> {
    List<Notification> findByTransferId(Long transferId);

    List<Notification> findByType(NotificationType type);

    List<Notification> findByChannel(NotificationChannel channel);

    List<Notification> findBySentAtIsNotNull();

    List<Notification> findByTransferIdOrderBySentAtDesc(Long transferId);
}
