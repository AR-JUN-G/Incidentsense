package com.sense.incident.dto;

import jakarta.validation.constraints.Min;



import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;

public record IncidentAlertRequest(
                @NotBlank(message = "Service name is required") @Size(min = 3, max = 50, message = "Service name must be between 3 to 50 characters") String serviceName,

                @NotBlank(message = "Endpoint is required") @Size(max = 250, message = "Endpoint Length cant be more than 250 characters") String endpoint,

                @NotNull @Min(value = 100, message = "Invalid Status code") @Max(value = 599, message = "Invalid Status code") Integer httpStatus,
                @Size(max = 500, message = "Error message is too long") String errorMessage) {

}
