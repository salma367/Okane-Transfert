package org.example.okanetransfert.services.impl;

import org.example.okanetransfert.dto.request.ClientRegisterRequestDTO;
import org.example.okanetransfert.dto.request.LoginRequestDTO;
import org.example.okanetransfert.dto.response.ClientResponseDTO;
import org.example.okanetransfert.dto.response.LoginResponseDTO;
import org.example.okanetransfert.entities.Client;
import org.example.okanetransfert.mappers.UserMapper;
import org.example.okanetransfert.repositories.ClientRepository;
import org.example.okanetransfert.repositories.UserRepository;
import org.example.okanetransfert.services.interfaces.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final ClientRepository clientRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(
            UserRepository userRepository,
            ClientRepository clientRepository,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.clientRepository = clientRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public ClientResponseDTO registerClient(ClientRegisterRequestDTO request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        if (clientRepository.existsByCin(request.getCin())) {
            throw new RuntimeException("CIN already exists");
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());

        Client client = userMapper.toClientEntityFromRegisterRequest(
                request,
                encodedPassword
        );

        Client savedClient = clientRepository.save(client);

        return userMapper.toClientResponseDTO(savedClient);
    }

    @Override
    public LoginResponseDTO login(LoginRequestDTO request) {
        // Later:
        // 1. Find user by email
        // 2. Check password
        // 3. Generate JWT token
        // 4. Return LoginResponseDTO

        throw new UnsupportedOperationException("Login not implemented yet");
    }

    @Override
    public void logout() {
        // With JWT stateless auth, logout can be handled on frontend
        // or with token blacklist later.
    }
}