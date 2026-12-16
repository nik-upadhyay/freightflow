package com.freightflow.booking;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.net.URI;
import java.util.*;

import java.util.concurrent.ConcurrentHashMap;


@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {
    private final Map<String, Booking> store = new ConcurrentHashMap<>();
    private final SlotPolicy slotPolicy;;

    public BookingController(SlotPolicy slotPolicy) {
        this.slotPolicy = slotPolicy;
    }

    @PostMapping
    public ResponseEntity<Booking> create(@Valid @RequestBody CreateBookingRequest r)
    {
        if (!slotPolicy.isAllowed(r.slot())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
                "Slot must be between 2 hours to 14 days from now");
        }
        Booking b = new Booking(UUID.randomUUID().toString(),r.containerId(),
                                r.gateId(), r.slot(),r.weightKg(), BookingStatus.CONFIRMED);
        store.put(b.id(), b);
        return ResponseEntity.created(URI.create("/api/v1/bookings/" + b.id())).body(b);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Booking> get(@PathVariable String id) {
        return Optional.ofNullable(store.get(id))
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());                          
    }
}
