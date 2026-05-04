package com.hkg.designpastebin.cache;

import java.time.Duration;
import java.time.Instant;

public final class XFetchRefreshPolicy {
    public boolean shouldRefresh(Instant now, Instant expiresAt, Duration recomputeDuration, double beta, double random01) {
        if (random01 <= 0.0 || random01 >= 1.0) {
            throw new IllegalArgumentException("random01 must be in (0, 1)");
        }
        if (beta <= 0.0) {
            throw new IllegalArgumentException("beta must be positive");
        }
        double secondsToExpiry = Duration.between(now, expiresAt).toMillis() / 1000.0;
        double threshold = beta * recomputeDuration.toMillis() / 1000.0 * -Math.log(random01);
        return secondsToExpiry <= threshold;
    }
}
