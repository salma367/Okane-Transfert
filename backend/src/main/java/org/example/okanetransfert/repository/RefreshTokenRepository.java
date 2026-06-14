package org.example.okanetransfert.repository;

import org.example.okanetransfert.entity.RefreshToken;
import org.example.okanetransfert.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    Optional<RefreshToken> findByTokenHashAndRevokedAtIsNull(String tokenHash);

    List<RefreshToken> findAllByUser(User user);

    void deleteByUser(User user);

    void deleteByTokenHash(String tokenHash);

    void deleteAllByExpiresAtBefore(LocalDateTime dateTime);
}