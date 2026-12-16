package com.freightflow.booking;

import jakarta.validation.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class CreateBookingRequestValidationTest {

 private static Validator validator;
 private static final LocalDateTime ANY_SLOT = LocalDateTime.of(2026, 12, 10, 12, 0);

 @BeforeAll
 static void setUp() { validator = Validation.buildDefaultValidatorFactory().getValidator(); }

 private static CreateBookingRequest withContainerId(String id) {
 return new CreateBookingRequest(id, "GATE-01", ANY_SLOT, 12000);
 }

 private static CreateBookingRequest withWeight(Integer kg) {
 return new CreateBookingRequest("MSKU1234567", "GATE-01", ANY_SLOT, kg);
 }

 @ParameterizedTest(name = "containerId=[{0}] -> valid={1}")
 @CsvSource({
 "MSKU1234567, true", // EP: valid
 "ABCD0000000, true", // EP: valid, different letters/digits
 "MSKU123456, false", // BVA: length 10
 "MSKU12345678, false", // BVA: length 12
 "MSK11234567, false", // 11 chars but 3 letters + 8 digits
 "msku1234567, false", // lowercase
 "'', false", // empty string
 "' ', false", // blank
 ", false" // null (unquoted empty value = null)
 })
 void containerId_partitionsAndBoundaries(String containerId, boolean valid) {
 assertThat(validator.validateProperty(withContainerId(containerId), "containerId").isEmpty())
 .isEqualTo(valid);
 }

 @ParameterizedTest(name = "weightKg={0} -> valid={1}")
 @CsvSource({
 ", false", // missing
 "-1, false", // EP: below range
 "0, false", // BVA min: just outside
 "1, true", // BVA min: on
 "2, true", // BVA min: just inside
 "15000, true", // EP: in range
 "30479, true", // BVA max: just inside
 "30480, true", // BVA max: on
 "30481, false" // BVA max: just outside
})
 void weightKg_partitionsAndBoundaries(Integer weightKg, boolean valid) {
 assertThat(validator.validateProperty(withWeight(weightKg), "weightKg").isEmpty())
 .isEqualTo(valid);
}
}