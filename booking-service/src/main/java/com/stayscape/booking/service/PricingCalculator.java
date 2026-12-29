package com.stayscape.booking.service;

import com.stayscape.booking.exception.InvalidBookingStateException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public class PricingCalculator {

  public record PricingBreakdown(
      int nightsCount,
      BigDecimal nightlyRate,
      BigDecimal totalAmount) {}

  public PricingBreakdown calculate(
      LocalDate checkInDate, LocalDate checkOutDate, BigDecimal nightlyRate) {
    Objects.requireNonNull(checkInDate, "checkInDate must not be null");
    Objects.requireNonNull(checkOutDate, "checkOutDate must not be null");
    Objects.requireNonNull(nightlyRate, "nightlyRate must not be null");

    if (!checkOutDate.isAfter(checkInDate)) {
      throw new InvalidBookingStateException(
          "checkOutDate must be after checkInDate");
    }

    if (nightlyRate.signum() < 0) {
      throw new InvalidBookingStateException(
          "nightlyRate must not be negative");
    }

    int nightsCount = Math.toIntExact(ChronoUnit.DAYS.between(checkInDate, checkOutDate));
    BigDecimal normalizedRate = nightlyRate.setScale(2, RoundingMode.HALF_UP);
    BigDecimal totalAmount =
        normalizedRate.multiply(BigDecimal.valueOf(nightsCount)).setScale(2, RoundingMode.HALF_UP);

    return new PricingBreakdown(nightsCount, normalizedRate, totalAmount);
  }
}