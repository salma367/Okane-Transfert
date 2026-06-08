package org.example.okanetransfert.service.impl;

import org.example.okanetransfert.dto.request.UpdateUserRequestDTO;
import org.example.okanetransfert.dto.response.ClientResponseDTO;
import org.example.okanetransfert.entity.Client;
import org.example.okanetransfert.enums.RoleUser;
import org.example.okanetransfert.mapper.UserMapper;
import org.example.okanetransfert.repository.ClientRepository;
import org.example.okanetransfert.repository.UserRepository;
import org.example.okanetransfert.security.CustomUserDetails;
import org.example.okanetransfert.service.ClientService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public ClientServiceImpl(
            ClientRepository clientRepository,
            UserRepository userRepository,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder
    ) {
        this.clientRepository = clientRepository;
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientResponseDTO> getAllClients() {
        return clientRepository.findAll()
                .stream()
                .filter(c -> c.getRole() == RoleUser.CLIENT)
                .map(userMapper::toClientResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClientResponseDTO getClientById(Long id) {
        Client client = findClientOrThrow(id);
        return userMapper.toClientResponseDTO(client);
    }

    @Override
    public ClientResponseDTO updateClientProfile(Long id, UpdateUserRequestDTO request) {
        Client client = findClientOrThrow(id);

        if (request.getFirstName() != null) {
            client.setFirstName(request.getFirstName());
        }

        if (request.getLastName() != null) {
            client.setLastName(request.getLastName());
        }

        if (request.getPhoneNumber() != null) {
            client.setPhoneNumber(request.getPhoneNumber());
        }

        if (request.getEmail() != null && !request.getEmail().equals(client.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new RuntimeException("Email already exists");
            }

            client.setEmail(request.getEmail());
        }

        //usually the cin should not be changed by the client freely, m keeping it for now
        if (request.getCin() != null && !request.getCin().isBlank()) {
            if (!request.getCin().equals(client.getCin())
                    && clientRepository.existsByCin(request.getCin())) {
                throw new RuntimeException("CIN already exists");
            }

            client.setCin(request.getCin());
        }

        Client savedClient = clientRepository.save(client);

        return userMapper.toClientResponseDTO(savedClient);
    }

    private Client findClientOrThrow(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found with id: " + id));
    }
    @Override
    public Long getCurrentClientId(CustomUserDetails currentUser) {
        if (currentUser == null) {
            throw new AccessDeniedException("Authentication required");
        }

        if (currentUser.getRole() != RoleUser.CLIENT) {
            throw new AccessDeniedException("Only clients can access this endpoint");
        }

        return currentUser.getId();
    }
}