package com.sense.incident.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;

import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.sense.incident.domain.Incident;
import com.sense.incident.domain.InvestigationStatus;
import com.sense.incident.domain.UpsertResult;

import org.springframework.transaction.annotation.Transactional;

@Repository
public class IncidentRepository {

    private final JdbcClient jdbcClient;

    public IncidentRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Transactional
    public UpsertResult upsert(
            String fingerprint,
            String serviceName,
            String endpoint,
            Integer httpStatus,
            String errorMessage,
            Instant seenAt) {

        String sql = """
                INSERT INTO incidents (fingerprint,service_name,endpoint,http_status,error_message,first_seen_at,last_seen_at)
                VALUES(:fingerprint,:service_name,:endpoint,:http_status,:error_message,:seen_at,:seen_at)
                ON CONFLICT(fingerprint) DO UPDATE SET
                    last_seen_at = GREATEST(incidents.last_seen_at,EXCLUDED.last_seen_at),
                    occurrence_count=incidents.occurrence_count + 1
                RETURNING *,(xmax = 0) AS inserted
                """;

        return jdbcClient.sql(sql)
                .param("fingerprint", fingerprint)
                .param("service_name", serviceName)
                .param("endpoint", endpoint)
                .param("http_status", httpStatus)
                .param("error_message", errorMessage)
                .param("seen_at", Timestamp.from(seenAt))
                .query((rs, rowNum) -> mapUpsertResult(rs, rowNum)) // this::mapUpsertResult
                .single();
    }

    private UpsertResult mapUpsertResult(ResultSet rs, int rowNum) throws SQLException {
        Incident incident = new Incident(
                rs.getObject("id", UUID.class),
                rs.getString("fingerprint"),
                rs.getString("service_name"),
                rs.getString("endpoint"),
                rs.getString("error_message"),
                rs.getObject("http_status", Integer.class),
                rs.getInt("occurrence_count"),
                InvestigationStatus.valueOf(rs.getString("status")),
                rs.getTimestamp("first_seen_at").toInstant(),
                rs.getTimestamp("last_seen_at").toInstant());
        boolean inserted = rs.getBoolean("inserted");
        return new UpsertResult(incident, !inserted);
    }
}
