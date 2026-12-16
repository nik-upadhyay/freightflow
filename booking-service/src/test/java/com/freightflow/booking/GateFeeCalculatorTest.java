package com.freightflow.booking;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.math.BigDecimal;
import java.time.*;

import static org.assertj.core.api.Assertions.assertThat;

class GateFeeCalculatorTest {

 private final GateFeeCalculator calc = new GateFeeCalculator();

 @ParameterizedTest(name = "R{index}: slot={0}, tier={1}, coupon={2} -> fee {3}")
 @CsvSource({
 "2026-12-10T12:00, STANDARD, , 1000",
 "2026-12-10T12:00, PREMIUM, , 850",
 "2026-12-10T12:00, STANDARD, GATE10, 900",
 "2026-12-10T12:00, PREMIUM, GATE10, 765",
 // Collapsed rules: coupon is "don't care" at peak -> test with the VALID coupon (riskiest)
 "2026-12-10T08:00, STANDARD, GATE10, 1200",
 "2026-12-10T08:00, PREMIUM, GATE10, 1020"
 })
 void gateFee_decisionTable(LocalDateTime slot, CustomerTier tier, String coupon, BigDecimal expected) {
 assertThat(calc.feeFor(slot, tier, coupon)).isEqualByComparingTo(expected);
 }

 @ParameterizedTest(name = "{0} -> peak={1}")
 @CsvSource({
 "06:59, false", "07:00, true", "07:01, true", // start boundary (3-value)
 "10:59, true", "11:00, false", "11:01, false" // end boundary (3-value)
 })
 void peakWindow_boundaries(LocalTime time, boolean peak) {
 assertThat(GateFeeCalculator.isPeak(time)).isEqualTo(peak);
 }
}