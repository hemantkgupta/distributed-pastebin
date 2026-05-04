package com.hkg.designpastebin.abuse;

import com.hkg.designpastebin.common.PasteMetadata;
import com.hkg.designpastebin.common.SafetyVerdict;

public interface AbuseScanner {
    SafetyVerdict scan(PasteMetadata metadata, byte[] body);
}
