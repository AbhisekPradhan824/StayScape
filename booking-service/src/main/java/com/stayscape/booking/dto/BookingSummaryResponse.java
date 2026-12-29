package com.stayscape.booking.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.stayscape.booking.entity.BookingStatus;

public record BookingSummaryResponse(
		Long id,
		String bookingReference, 
		Long propertyId,
		LocalDate checkInDate,
		LocalDate checkOutDate,
		Integer nightsCount,
		BigDecimal totalAmount,
		BookingStatus status) {

}
