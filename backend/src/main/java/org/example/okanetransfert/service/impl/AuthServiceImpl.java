package org.example.okanetransfert.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dto.request.ClientRegisterRequestDTO;
import org.example.okanetransfert.dto.request.LoginRequestDTO;
import org.example.okanetransfert.dto.response.ClientResponseDTO;
import org.example.okanetransfert.dto.response.LoginResponseDTO;
import org.example.okanetransfert.entity.Client;
import org.example.okanetransfert.entity.User;
import org.example.okanetransfert.mapper.UserMapper;
import org.example.okanetransfert.repository.ClientRepository;
import org.example.okanetransfert.repository.UserRepository;
import org.example.okanetransfert.security.CustomUserDetails;
import org.example.okanetransfert.security.JwtUtil;
import org.example.okanetransfert.security.TokenHashUtil;
import org.example.okanetransfert.service.AuthService;
import org.example.okanetransfert.service.EmailService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.util.UUID;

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
    private final EmailService emailService;

    @Value("${app.frontend-url:http://localhost:4200}")
    private String frontendUrl;

    @Override
    public ClientResponseDTO registerClient(ClientRegisterRequestDTO request) {
        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        if (clientRepository.existsByCin(request.getCin())) {
            throw new RuntimeException("CIN already exists");
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());

        String rawVerificationToken = UUID.randomUUID().toString();
        String verificationTokenHash = TokenHashUtil.sha256(rawVerificationToken);

        Client client = userMapper.toClientEntityFromRegisterRequest(
                request,
                encodedPassword
        );

        client.setEmail(email);

        // Only clients register themselves, so clients must verify their email
        client.setEmailVerified(false);
        client.setVerificationTokenHash(verificationTokenHash);
        client.setVerificationTokenExpiresAt(LocalDateTime.now().plusHours(24));

        Client savedClient = clientRepository.save(client);

        String verificationLink = UriComponentsBuilder
                .fromUriString(frontendUrl)
                .path("/auth/verify-email")
                .queryParam("token", rawVerificationToken)
                .build()
                .toUriString();

        emailService.sendVerificationEmail(savedClient.getEmail(), verificationLink);

        System.out.println("CLIENT EMAIL VERIFICATION LINK = " + verificationLink);

        return userMapper.toClientResponseDTO(savedClient);
    }

    @Override
    @Transactional(readOnly = true)
    public LoginResponseDTO login(LoginRequestDTO request) {
        String email = request.getEmail().trim().toLowerCase();

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        request.getPassword()
                )
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean isClient = "CLIENT".equalsIgnoreCase(userDetails.getRole().name());

        if (isClient && !user.isEmailVerified()) {
            throw new RuntimeException("Please verify your email before logging in");
        }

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
    @Transactional
    public void verifyEmail(String token) {


        String tokenHash = TokenHashUtil.sha256(token);


        User user = userRepository.findByVerificationTokenHash(tokenHash)
                .orElseThrow(() -> new RuntimeException("Invalid verification token"));

        if (user.getVerificationTokenExpiresAt() == null) {
            throw new RuntimeException("Verification expiration date is null");
        }

        if (user.getVerificationTokenExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Verification token expired");
        }

        user.setEmailVerified(true);
        user.setVerificationTokenHash(null);
        user.setVerificationTokenExpiresAt(null);

        userRepository.save(user);


    }
    @Override
    public void logout() {
        // Stateless JWT: frontend deletes the token.
    }
}