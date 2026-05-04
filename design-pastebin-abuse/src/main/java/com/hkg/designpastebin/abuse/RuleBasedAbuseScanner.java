package com.hkg.designpastebin.abuse;

import com.hkg.designpastebin.common.PasteMetadata;
import com.hkg.designpastebin.common.PasteMode;
import com.hkg.designpastebin.common.SafetyCategory;
import com.hkg.designpastebin.common.SafetyVerdict;

import java.nio.charset.StandardCharsets;
import java.util.EnumSet;
import java.util.Locale;

public final class RuleBasedAbuseScanner implements AbuseScanner {
    @Override
    public SafetyVerdict scan(PasteMetadata metadata, byte[] body) {
        if (metadata.mode() == PasteMode.ZERO_KNOWLEDGE) {
            return SafetyVerdict.flagged(EnumSet.of(SafetyCategory.REVIEW_REQUIRED), "rule-v1");
        }
        String text = new String(body, StandardCharsets.UTF_8).toLowerCase(Locale.ROOT);
        EnumSet<SafetyCategory> categories = EnumSet.noneOf(SafetyCategory.class);
        if (text.contains("begin rsa private key") || text.contains("akia") || text.contains("password=")) {
            categories.add(SafetyCategory.SECRET_LEAK);
        }
        if (text.contains("malware") || text.contains("powershell -enc")) {
            categories.add(SafetyCategory.MALWARE);
        }
        if (text.contains("phishing") || text.contains("login.example-secure")) {
            categories.add(SafetyCategory.PHISHING);
        }
        if (text.contains("free crypto") || text.contains("casino bonus")) {
            categories.add(SafetyCategory.SPAM);
        }
        return categories.isEmpty() ? SafetyVerdict.clean("rule-v1") : SafetyVerdict.flagged(categories, "rule-v1");
    }
}
