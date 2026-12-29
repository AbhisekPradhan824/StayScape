package com.stayscape.booking.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateBookingRequest(
		@NotNull Long propertyId,
		@NotNull Long guestId,
		@NotNull Long hostId,
		@NotNull @FutureOrPresent LocalDate checkInDate,
		@NotNull @Future LocalDate checkOutDate,
		@NotNull @Positive Integer guestsCount,
		@NotNull @Positive BigDecimal nightlyRate
		) {}
