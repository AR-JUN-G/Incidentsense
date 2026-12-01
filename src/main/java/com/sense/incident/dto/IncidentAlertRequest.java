package com.sense.incident.dto;

import jakarta.validation.constraints.Min;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;

public record IncidentAlertRequest(
                @NotBlank(message = "Service name is required") @Size(min = 3, max = 50, message = "Service name must be between 3 to 50 characters") String serviceName,

                @NotBlank(message = "Endpoint is required") @Size(max = 250, message = "Endpoint Length cant be more than 250 characters") String endpoint,

                @NotNull @Min(value = 100, message = "Invalid Status code") @Max(value = 599, message = "Invalid Status code") Integer httpStatus,
                @Size(max = 500, message = "Error message is too long") String errorMessage) {

        public String calculateFingerPrint() {
                try {
                        long bucket = Instant.now().getEpochSecond() / 300;

                        String rawKey = String.join("|",
                                        serviceName.trim().toLowerCase(),
                                        endpoint.trim().toLowerCase(),
                                        String.valueOf(httpStatus),
                                        String.valueOf(bucket));

                        MessageDigest digest = MessageDigest.getInstance("SHA-256");
                        byte[] hashCode = digest.digest(rawKey.getBytes(StandardCharsets.UTF_8));
                        String hexCode = HexFormat.of().formatHex(hashCode);
                        return hexCode;
                } catch (NoSuchAlgorithmException e) {
                        throw new IllegalStateException("SHA-256 Algorithm not available", e);
                }
        }

}
