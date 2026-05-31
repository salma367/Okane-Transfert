package org.example.okanetransfert.service.impl;

import org.example.okanetransfert.dto.request.NotificationRequestDTO;
import org.example.okanetransfert.dto.response.NotificationResponseDTO;
import org.example.okanetransfert.entities.*;
import org.example.okanetransfert.repositories.*;
import org.example.okanetransfert.mappers.NotificationMapper;
import org.example.okanetransfert.service.interfaces.NotificationService;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository repo;
    private final TransferRepository transferRepo;

    public NotificationServiceImpl(NotificationRepository repo,
                                   TransferRepository transferRepo) {
        this.repo = repo;
        this.transferRepo = transferRepo;
    }

    @Override
    public NotificationResponseDTO sendNotification(NotificationRequestDTO dto) {

        Transfer transfer = transferRepo.findById(dto.getTransferId())
                .orElseThrow(() -> new RuntimeException("Transfer not found"));

        Notification n = NotificationMapper.toEntity(dto, transfer);

        n.send(); // logique UML

        return NotificationMapper.toDTO(repo.save(n));
    }

    @Override
    public List<NotificationResponseDTO> getByTransfer(Long transferId) {

        return repo.findByTransferId(transferId)
                .stream()
                .map(NotificationMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<NotificationResponseDTO> getAll() {

        return repo.findAll()
                .stream()
                .map(NotificationMapper::toDTO)
                .collect(Collectors.toList());
    }
}