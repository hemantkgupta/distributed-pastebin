package com.hkg.designpastebin.cache;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class XFetchRefreshPolicyTest {
    @Test
    void refreshesWhenExpiryIsInsideProbabilisticThreshold() {
        XFetchRefreshPolicy policy = new XFetchRefreshPolicy();

        boolean refresh = policy.shouldRefresh(Instant.EPOCH, Instant.EPOCH.plusMillis(100),
                Duration.ofSeconds(5), 1.0, 0.5);

        assertThat(refresh).isTrue();
    }
}
