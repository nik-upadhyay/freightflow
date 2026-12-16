package com.freightflow.booking;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.time.*;

import static org.assertj.core.api.Assertions.assertThat;

class SlotPolicyTest {

 private static final Instant NOW = Instant.parse("2026-12-03T10:00:00Z");
 private static final LocalDateTime NOW_LOCAL = LocalDateTime.ofInstant(NOW, ZoneOffset.UTC);
 private final SlotPolicy policy = new SlotPolicy(Clock.fixed(NOW, ZoneOffset.UTC));

 @ParameterizedTest(name = "now + {0}s -> allowed={1}")
 @CsvSource({
 "-60, false", // EP: past
 "7199, false", // BVA min: 1h59m59s
 "7200, true", // BVA min: exactly 2h
 "7201, true", // BVA min: just inside
 "86400, true", // EP: valid middle (1 day)
 "1209599, true", // BVA max: 14d - 1s
 "1209600, true", // BVA max: exactly 14d
 "1209601, false" // BVA max: 14d + 1s
 })
 void slotLeadTime_boundaries(long offsetSeconds, boolean allowed) {
 assertThat(policy.isAllowed(NOW_LOCAL.plusSeconds(offsetSeconds))).isEqualTo(allowed);
 }
}