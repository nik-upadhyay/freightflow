package com.freightflow.booking;
import java.time.LocalDateTime;
public record Booking(String id, String containerId, String gateId, LocalDateTime slot, BookingStatus status) {
}
