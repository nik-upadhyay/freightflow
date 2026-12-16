package com.freightflow.booking;

import java.math.*;
import java.time.*;

public class GateFeeCalculator {
    static final BigDecimal BASE_FEE = BigDecimal.valueOf(1000);
    static final LocalTime PEAK_START = LocalTime.of(7, 0);
    static final LocalTime PEAK_END = LocalTime.of(11, 0);
    static final String COUPON = "GATE10";

    public BigDecimal feeFor(LocalDateTime slot, CustomerTier customerTier, String couponCode) {
        BigDecimal fee = BASE_FEE;

        if(isPeak(slot.toLocalTime())) {
            fee = fee.multiply(BigDecimal.valueOf(1.20));
        }else if (COUPON.equals(couponCode)) {
            fee = fee.multiply(BigDecimal.valueOf(0.90)); // no coupons avl at peak hours
        }
        if(customerTier == CustomerTier.PREMIUM) {
            fee = fee.multiply(BigDecimal.valueOf(0.85));
        }

        return fee.setScale(0, RoundingMode.HALF_UP);
    }

    static boolean isPeak(LocalTime time) {
        return !time.isBefore(PEAK_START) && time.isBefore(PEAK_END);
    }

}

