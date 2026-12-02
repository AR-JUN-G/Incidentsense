package com.sense.incident.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.util.HexFormat;
import java.util.Locale;

import org.springframework.stereotype.Component;

import com.sense.incident.dto.IncidentAlertRequest;

@Component
public class FingerprintGenerator {

    private final Clock clock;
    private final long WINDOW_SECONDS = 300;

    public FingerprintGenerator(Clock clock) {
        this.clock = clock;
    }

    public String generate(IncidentAlertRequest request) {
        try {
            long timeBucket = clock.instant().getEpochSecond() / this.WINDOW_SECONDS;

            String rawKey = String.join("|",
                    request.serviceName().trim().toLowerCase(Locale.ROOT),
                    request.endpoint().trim().toLowerCase(Locale.ROOT),
                    String.valueOf(request.httpStatus()),
                    String.valueOf(timeBucket));

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashCode = digest.digest(rawKey.getBytes(StandardCharsets.UTF_8));
            String hexCode = HexFormat.of().formatHex(hashCode);
            return hexCode;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 Algorithm not available", e);
        }
    }
}
