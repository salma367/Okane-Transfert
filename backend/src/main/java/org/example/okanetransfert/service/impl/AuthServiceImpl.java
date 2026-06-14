package org.example.okanetransfert.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.dto.request.ClientRegisterRequestDTO;
import org.example.okanetransfert.dto.request.LoginRequestDTO;
import org.example.okanetransfert.dto.request.LogoutRequestDTO;
import org.example.okanetransfert.dto.request.RefreshTokenRequestDTO;
import org.example.okanetransfert.dto.response.AuthTokensResponseDTO;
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
import org.example.okanetransfert.service.RefreshTokenService;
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
    private final RefreshTokenService refreshTokenService;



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
    @Transactional
    public LoginResponseDTO login(LoginRequestDTO request) {

         /*Normalize the email before authentication.
          This avoids login issues caused by uppercase letters or spaces.
         */
        String email = request.getEmail().trim().toLowerCase();

        /*
          Authenticate the user using Spring Security.
         If the credentials are invalid, Spring Security will throw an exception.
         */
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        request.getPassword()
                )
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        /*
          Load the real User entity from the database.
          We need the User entity to create and store the refresh token.
         */
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        /*
         Only clients must verify their email before login.
          Admins and agents are not blocked by email verification.
         */
        boolean isClient = "CLIENT".equalsIgnoreCase(userDetails.getRole().name());

        if (isClient && !user.isEmailVerified()) {
            throw new RuntimeException("Please verify your email before logging in");
        }

        /*
          Generate a short-lived JWT access token.
          This token will be used for protected API requests.
         */
        String accessToken = jwtUtil.generateToken(
                user.getEmail(),
                user.getId(),
                userDetails.getRole()
        );

        /*
         Generate a long-lived refresh token.
         The raw refresh token is returned to the frontend.
         Only its hash is stored in the database.
         */
        String refreshToken = refreshTokenService.createRefreshToken(user);

        /*
          Return both tokens to the frontend.
         */
        return new LoginResponseDTO(
                user.getId(),
                user.getEmail(),
                userDetails.getRole().name(),
                accessToken,
                accessToken,
                refreshToken,
                "Bearer"
        );
    }

    @Override
    @Transactional
    public AuthTokensResponseDTO refreshToken(RefreshTokenRequestDTO request) {
        /*
         The refresh token is sent by the frontend.
         We trim it to avoid issues caused by accidental spaces.
         */
        String rawRefreshToken = request.getRefreshToken().trim();

        /*
          Validate the refresh token.
          The service checks if the token exists, is not revoked, and is not expired.
          It returns the associated user if everything is valid.
         */
        User user = refreshTokenService.validateRefreshTokenAndGetUser(rawRefreshToken);

        /*
          Optional but recommended:
          If the account is disabled, blocked, or inactive, we should not renew the session.

          Adapt this part depending on your User entity.
          If your User has "enabled", keep this.
         */
        if (!user.getStatus()) {
            refreshTokenService.revokeAllUserRefreshTokens(user);
            throw new RuntimeException("User account is disabled");
        }

        /*
          Clients must remain email-verified.
          This protects the system if a client's email verification status changes later.
         */
        boolean isClient = "CLIENT".equalsIgnoreCase(user.getRole().name());

        if (isClient && !user.isEmailVerified()) {
            refreshTokenService.revokeAllUserRefreshTokens(user);
            throw new RuntimeException("Please verify your email before continuing");
        }

        /*
          Refresh Token Rotation:
          The old refresh token is revoked before creating a new one.
         */
        refreshTokenService.revokeRefreshToken(rawRefreshToken);

        /*
          Generate a new short-lived JWT access token.
         */
        String newAccessToken = jwtUtil.generateToken(
                user.getEmail(),
                user.getId(),
                user.getRole()
        );

        /*
          Generate a new refresh token.
          Only the hash is stored in the database.
         */
        String newRefreshToken = refreshTokenService.createRefreshToken(user);

        /*
          Return the new token pair to the frontend.
         */
        return new AuthTokensResponseDTO(
                newAccessToken,
                newRefreshToken,
                "Bearer"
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
    @Transactional
    public void logout(LogoutRequestDTO request) {
        /*
         * In the hybrid JWT + Refresh Token strategy,
         * logout means revoking the refresh token.
         *
         * The current access token may remain valid until it expires,
         * but the user will not be able to renew the session anymore.
         */
        String rawRefreshToken = request.getRefreshToken().trim();

        refreshTokenService.revokeRefreshToken(rawRefreshToken);
    }
}