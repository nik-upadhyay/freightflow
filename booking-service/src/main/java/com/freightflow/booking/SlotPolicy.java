package com.freightflow.booking;

import org.springframework.context.annotation.*;
import org.springframework.stereotype.Component;

import java.time.*;

@Component
public class SlotPolicy {
    static final Duration MIN_SLOT_DURATION = Duration.ofHours(2);
    static final Duration MAX_SLOT_DURATION = Duration.ofDays(14);

    private final Clock clock;

    public SlotPolicy(Clock clock) {
        this.clock = clock;
    }

    public boolean isAllowed(LocalDateTime slot) {
        LocalDateTime now = LocalDateTime.now(clock);
        return !slot.isBefore(now.plus(MIN_SLOT_DURATION))
        && !slot.isAfter(now.plus(MAX_SLOT_DURATION));
    }
}