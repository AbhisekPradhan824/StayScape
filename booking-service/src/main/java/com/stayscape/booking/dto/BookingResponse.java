package com.stayscape.booking.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import com.stayscape.booking.entity.BookingStatus;

public record BookingResponse(
		Long id, 
		String bookingReference,
		Long propertyId,
		Long guestId,
		Long hostId,
		LocalDate checkInDate,
		LocalDate checkOutDate,
		Integer guestsCount,
		Integer nightsCount,
		BigDecimal nightlyRate,
		BigDecimal totalAmount,
		BookingStatus status,
		Instant expiresAt,
		String cancellationReason,
		Instant createdAt,
		Instant updatedAt) {}
