package com.hkg.designpastebin.abuse;

import com.hkg.designpastebin.common.PasteId;
import com.hkg.designpastebin.common.PasteMetadata;
import com.hkg.designpastebin.common.PasteMode;
import com.hkg.designpastebin.common.PasteStatus;
import com.hkg.designpastebin.common.SafetyCategory;
import com.hkg.designpastebin.common.Visibility;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class RuleBasedAbuseScannerTest {
    @Test
    void flagsSecretLeaks() {
        RuleBasedAbuseScanner scanner = new RuleBasedAbuseScanner();

        var verdict = scanner.scan(metadata(), "password=hunter2".getBytes());

        assertThat(verdict.clean()).isFalse();
        assertThat(verdict.categories()).contains(SafetyCategory.SECRET_LEAK);
    }

    private PasteMetadata metadata() {
        return new PasteMetadata(new PasteId("Abc123xyZ0"), Optional.empty(), Visibility.PUBLIC, PasteMode.SERVER_VISIBLE,
                PasteStatus.PENDING, "gcs://bucket/a", "sha", 3, Instant.EPOCH, Optional.empty(),
                Optional.empty(), false, Optional.empty(), 0);
    }
}
