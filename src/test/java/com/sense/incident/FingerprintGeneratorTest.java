package com.sense.incident;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import com.sense.incident.dto.IncidentAlertRequest;
import com.sense.incident.service.FingerprintGenerator;

class FingerprintGeneratorTest {

    @Test
    void generate_returns64LowercaseHexCharacters() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-02T12:00:00Z"), ZoneOffset.UTC);
        FingerprintGenerator generator = new FingerprintGenerator(clock);
        IncidentAlertRequest request = new IncidentAlertRequest(
                "payment-service", "/api/v1/charge", 500, "Timeout");

        String fingerprint = generator.generate(request);

        assertEquals(64, fingerprint.length());
        assertTrue(fingerprint.matches("^[0-9a-f]{64}$"), "Expected 64 lowercase hex characters");
    }

    @Test
    void generate_same5MinuteBucketWithNormalizedInput_returnsSameFingerprint() {
        Clock clock1 = Clock.fixed(Instant.parse("2026-12-02T12:00:05Z"), ZoneOffset.UTC);
        Clock clock2 = Clock.fixed(Instant.parse("2026-12-02T12:04:55Z"), ZoneOffset.UTC);

        FingerprintGenerator generator1 = new FingerprintGenerator(clock1);
        FingerprintGenerator generator2 = new FingerprintGenerator(clock2);

        IncidentAlertRequest request1 = new IncidentAlertRequest(
                "payment-service", "/api/v1/charge", 500, "Connection refused");
        IncidentAlertRequest request2 = new IncidentAlertRequest(
                "  Payment-Service  ", "  /API/V1/Charge ", 500, "Completely different error message");

        assertEquals(generator1.generate(request1), generator2.generate(request2));
    }

    @Test
    void generate_across5MinuteBoundary_returnsDifferentFingerprint() {
        Clock clockBeforeBoundary = Clock.fixed(Instant.parse("2026-12-02T12:04:59Z"), ZoneOffset.UTC);
        Clock clockAtBoundary = Clock.fixed(Instant.parse("2026-12-02T12:05:00Z"), ZoneOffset.UTC);

        FingerprintGenerator generatorBefore = new FingerprintGenerator(clockBeforeBoundary);
        FingerprintGenerator generatorAfter = new FingerprintGenerator(clockAtBoundary);

        IncidentAlertRequest request = new IncidentAlertRequest(
                "payment-service", "/api/v1/charge", 500, "Timeout");

        assertNotEquals(generatorBefore.generate(request), generatorAfter.generate(request));
    }

    @Test
    void generate_differentEndpointOrHttpStatusAtSameTimestamp_returnsDifferentFingerprint() {
        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-02T12:00:00Z"), ZoneOffset.UTC);
        FingerprintGenerator generator = new FingerprintGenerator(fixedClock);

        IncidentAlertRequest baseRequest = new IncidentAlertRequest(
                "payment-service", "/api/v1/charge", 500, "Error");
        IncidentAlertRequest differentEndpoint = new IncidentAlertRequest(
                "payment-service", "/api/v1/refund", 500, "Error");
        IncidentAlertRequest differentStatus = new IncidentAlertRequest(
                "payment-service", "/api/v1/charge", 503, "Error");

        String baseFingerprint = generator.generate(baseRequest);

        assertNotEquals(baseFingerprint, generator.generate(differentEndpoint));
        assertNotEquals(baseFingerprint, generator.generate(differentStatus));
    }
}