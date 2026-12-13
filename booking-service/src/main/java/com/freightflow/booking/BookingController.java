package com.freightflow.booking;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.*;

import java.util.concurrent.ConcurrentHashMap;


@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {
    private final Map<String, Booking> store = new ConcurrentHashMap<>();

    @PostMapping
    public ResponseEntity<Booking> create(@Valid @RequestBody CreateBookingRequest r)
    {
        Booking b = new Booking(UUID.randomUUID().toString(),r.conteinerId(),
                                r.gateId(), r.slot(), BookingStatus.CONFIRMED);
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
