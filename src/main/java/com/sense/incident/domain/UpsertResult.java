package com.sense.incident.domain;

public record UpsertResult(
        Incident incident,
        boolean deduplicated) {

}
