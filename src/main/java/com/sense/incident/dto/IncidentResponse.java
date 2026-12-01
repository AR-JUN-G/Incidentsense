package com.sense.incident.dto;

import java.time.Instant;
import java.util.UUID;

import com.sense.incident.domain.InvestigationStatus;

public record IncidentResponse(
        UUID id,
        String fingerprint,
        String serviceName,
        String endpoint,
        String errorMessage,
        Integer httpStatus,
        Integer occurrenceCount,
        InvestigationStatus status,
        Instant firstSeenAt,
        Instant lastSeenAt,
        boolean deduplicated) {

}
