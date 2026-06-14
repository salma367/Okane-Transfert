package org.example.okanetransfert.task;

import lombok.RequiredArgsConstructor;
import org.example.okanetransfert.service.RefreshTokenService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RefreshTokenCleanupTask {

    private final RefreshTokenService refreshTokenService;

    /*
     * This task runs every day at 03:00 AM.
     * It removes expired refresh tokens from the database.
     */
    @Scheduled(cron = "0 0 3 * * *")
    public void cleanExpiredRefreshTokens() {
        refreshTokenService.deleteExpiredRefreshTokens();

        System.out.println("Expired refresh tokens cleanup completed.");
    }
}