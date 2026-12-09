package com.sense.incident.domain;

import java.time.Instant;
import java.util.UUID;

public record Incident(
        UUID id,
        String fingerprint,
        String serviceName,
        String endpoint,
        String errorMessage,
        Integer httpStatus,
        Integer occurrenceCount,
        InvestigationStatus status,
        Instant firstSeenAt,
        Instant lastSeenAt) {

}
