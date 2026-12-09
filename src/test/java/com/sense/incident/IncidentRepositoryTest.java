package com.sense.incident;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;

import com.sense.incident.domain.InvestigationStatus;
import com.sense.incident.domain.UpsertResult;
import com.sense.incident.repository.IncidentRepository;

import jakarta.transaction.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
public class IncidentRepositoryTest {
    @Autowired
    private IncidentRepository incidentRepository;
    @Autowired
    private JdbcClient jdbcClient;

    @BeforeEach
    void cleanTable() {
        jdbcClient.sql("TRUNCATE TABLE incidents CASCADE").update();
    }

    @Test
    void freshInsert_returnsNewIncidentWithCountOne() {
        Instant now = Instant.parse("2026-12-09T10:00:00Z");
        UpsertResult result = incidentRepository.upsert(
                "fp-checkout-500",
                "checkout-service",
                "api/v1/checkout",
                500,
                "NullPointerException in PaymentProcessor",
                now);

        assertThat(result.deduplicated()).isFalse();
        assertThat(result.incident().id()).isNotNull();
        assertThat(result.incident().occurrenceCount()).isEqualTo(1);
        assertThat(result.incident().status()).isEqualTo(InvestigationStatus.OPEN);
        assertThat(result.incident().firstSeenAt()).isEqualTo(now);
        assertThat(result.incident().lastSeenAt()).isEqualTo(now);
    }

    @Test
    void duplicateUpsert_incrementsCountAndUpdatesLastSeenAt() {
        Instant firstSeen = Instant.parse("2026-12-09T10:00:00Z");
        Instant secondSeen = firstSeen.plus(30, ChronoUnit.SECONDS);

        UpsertResult first = incidentRepository.upsert(
                "fp-auth-timeout",
                "auth-service",
                "/api/v1/login",
                504,
                "Upstream timeout",
                firstSeen);

        UpsertResult second = incidentRepository.upsert(
                "fp-auth-timeout",
                "auth-service",
                "/api/v1/login",
                504,
                "Upstream timeout",
                secondSeen);

        assertThat(second.deduplicated()).isTrue();
        assertThat(second.incident().id()).isEqualTo(first.incident().id());
        assertThat(second.incident().occurrenceCount()).isEqualTo(2);
        assertThat(second.incident().firstSeenAt()).isEqualTo(firstSeen);
        assertThat(second.incident().lastSeenAt()).isEqualTo(secondSeen);
    }

    @Test
    void outOfOrderClock_preservesNewerLastSeenAtWithoutFailingCheckConstraint() {
        Instant newerTimestamp = Instant.parse("2026-12-09T10:00:10Z");
        Instant olderTimestamp = newerTimestamp.minus(5, ChronoUnit.SECONDS);

        UpsertResult first = incidentRepository.upsert(
                "fp-inventory-db",
                "inventory-service",
                "/api/v1/stock",
                500,
                "Connection pool exhausted",
                newerTimestamp);

        UpsertResult second = incidentRepository.upsert(
                "fp-inventory-db",
                "inventory-service",
                "/api/v1/stock",
                500,
                "Connection pool exhausted",
                olderTimestamp);

        assertThat(second.deduplicated()).isTrue();
        assertThat(second.incident().id()).isEqualTo(first.incident().id());
        assertThat(second.incident().occurrenceCount()).isEqualTo(2);
        assertThat(second.incident().firstSeenAt()).isEqualTo(newerTimestamp);
        assertThat(second.incident().lastSeenAt()).isEqualTo(newerTimestamp);
    }
}
