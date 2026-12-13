package com.freightflow.booking;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record CreateBookingRequest(
    @NotBlank @Pattern(regexp = "[A-Z]{4}\\d{7}") String conteinerId,
    @NotBlank String gateId,
    @NotBlank @Future LocalDateTime slot){}

