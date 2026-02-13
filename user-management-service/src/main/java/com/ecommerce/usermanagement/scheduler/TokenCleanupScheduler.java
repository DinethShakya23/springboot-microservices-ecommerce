package com.ecommerce.usermanagement.scheduler;

import com.ecommerce.usermanagement.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TokenCleanupScheduler {

    private final RefreshTokenService refreshTokenService;

    /**
     * Cleanup expired refresh tokens every hour
     */
    @Scheduled(fixedRate = 3600000) // Every hour
    public void cleanupExpiredTokens() {
        log.debug("Running scheduled cleanup of expired refresh tokens");
        refreshTokenService.cleanupExpiredTokens();
    }
}
