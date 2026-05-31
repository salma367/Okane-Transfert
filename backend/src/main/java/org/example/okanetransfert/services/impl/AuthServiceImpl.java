package org.example.okanetransfert.services.impl;

import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dto.request.ClientRegisterRequestDTO;
import org.example.okanetransfert.dto.request.LoginRequestDTO;
import org.example.okanetransfert.dto.response.ClientResponseDTO;
import org.example.okanetransfert.dto.response.LoginResponseDTO;
import org.example.okanetransfert.entities.Client;
import org.example.okanetransfert.mappers.UserMapper;
import org.example.okanetransfert.repositories.ClientRepository;
import org.example.okanetransfert.repositories.UserRepository;
import org.example.okanetransfert.security.CustomUserDetails;
import org.example.okanetransfert.security.JwtUtil;
import org.example.okanetransfert.services.interfaces.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final ClientRepository clientRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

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
    @Transactional(readOnly = true)
    public LoginResponseDTO login(LoginRequestDTO request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        String token = jwtUtil.generateToken(
                userDetails.getUsername(),
                userDetails.getId(),
                userDetails.getRole()
        );

        return new LoginResponseDTO(
                userDetails.getId(),
                userDetails.getUsername(),
                userDetails.getRole().name(),
                token
        );
    }

    @Override
    public void logout() {
        // Stateless JWT: frontend deletes the token.
    }
}