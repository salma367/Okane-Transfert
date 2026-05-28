package org.example.okanetransfert.mappers;

import org.example.okanetransfert.dtos.NotificationDTO;
import org.example.okanetransfert.entities.Notification;

public class NotificationMapper {


    public static NotificationDTO toDTO(Notification entity){

        NotificationDTO dto= new NotificationDTO();

        dto.setId(entity.getId());

        dto.setSentAt(entity.getSentAt());

        dto.setChannel(entity.getChannel());

        dto.setType(entity.getType());

        dto.setMessage(entity.getMessage());

        dto.setTransferId(entity.getTransfer().getId());

        return dto;
    }


    public static Notification
    toEntity(NotificationDTO dto){

        Notification n= new Notification();

        n.setId(dto.getId());

        n.setSentAt(dto.getSentAt());

        n.setChannel(dto.getChannel());

        n.setType(dto.getType());

        n.setMessage(dto.getMessage());

        return n;
    }

}