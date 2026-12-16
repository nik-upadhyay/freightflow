package com.freightflow.booking;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record CreateBookingRequest(
    @NotBlank @Pattern(regexp = "[A-Z]{4}\\d{7}") String containerId,
    @NotBlank String gateId,
    @NotNull LocalDateTime slot,
    @NotNull @Min(1) @Max(30480) Integer weightKg
) {}
