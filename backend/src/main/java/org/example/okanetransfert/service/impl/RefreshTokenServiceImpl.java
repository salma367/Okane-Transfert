package org.example.okanetransfert.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.entity.RefreshToken;
import org.example.okanetransfert.entity.User;
import org.example.okanetransfert.exception.InvalidRefreshTokenException;
import org.example.okanetransfert.repository.RefreshTokenRepository;
import org.example.okanetransfert.security.TokenHashUtil;
import org.example.okanetransfert.service.RefreshTokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
@RequiredArgsConstructor
@Transactional
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.refresh-token-expiration-days:7}")
    private long refreshTokenExpirationDays;

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public String createRefreshToken(User user) {
        String rawRefreshToken = generateSecureToken();
        String tokenHash = TokenHashUtil.sha256(rawRefreshToken);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .tokenHash(tokenHash)
                .expiresAt(LocalDateTime.now().plusDays(refreshTokenExpirationDays))
                .createdAt(LocalDateTime.now())
                .revokedAt(null)
                .build();

        refreshTokenRepository.save(refreshToken);

        return rawRefreshToken;
    }

    @Override
    @Transactional(readOnly = true)
    public User validateRefreshTokenAndGetUser(String rawRefreshToken) {
        String tokenHash = TokenHashUtil.sha256(rawRefreshToken);

        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHashAndRevokedAtIsNull(tokenHash)
                .orElseThrow(() -> new InvalidRefreshTokenException("Invalid refresh token"));

        if (refreshToken.isExpired()) {
            throw new InvalidRefreshTokenException("Refresh token expired");
        }

        return refreshToken.getUser();
    }

    @Override
    public void revokeRefreshToken(String rawRefreshToken) {
        String tokenHash = TokenHashUtil.sha256(rawRefreshToken);

        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHashAndRevokedAtIsNull(tokenHash)
                .orElseThrow(() -> new InvalidRefreshTokenException("Invalid refresh token"));

        refreshToken.setRevokedAt(LocalDateTime.now());

        refreshTokenRepository.save(refreshToken);
    }

    @Override
    public void revokeAllUserRefreshTokens(User user) {
        /*
         * Revoke all active refresh tokens belonging to the user.
         * This is useful when an admin disables the account,
         * or when the user changes their password.
         */
        var refreshTokens = refreshTokenRepository.findAllByUser(user);

        refreshTokens.forEach(refreshToken -> {
            if (!refreshToken.isRevoked()) {
                refreshToken.setRevokedAt(LocalDateTime.now());
            }
        });

        refreshTokenRepository.saveAll(refreshTokens);
    }

    @Override
    public void deleteExpiredRefreshTokens() {
        refreshTokenRepository.deleteAllByExpiresAtBefore(LocalDateTime.now());
    }

    private String generateSecureToken() {
        byte[] randomBytes = new byte[64];
        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }
}