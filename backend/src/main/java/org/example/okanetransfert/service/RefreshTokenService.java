package org.example.okanetransfert.service;

import org.example.okanetransfert.entity.User;

public interface RefreshTokenService {

    String createRefreshToken(User user);

    User validateRefreshTokenAndGetUser(String rawRefreshToken);

    void revokeRefreshToken(String rawRefreshToken);

    void revokeAllUserRefreshTokens(User user);

    void deleteExpiredRefreshTokens();
}