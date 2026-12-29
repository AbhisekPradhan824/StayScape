package com.stayscape.booking.dto;

import org.springframework.stereotype.Component;

import com.stayscape.booking.entity.Booking;

@Component
public class BookingMapper {
	
	public BookingResponse toResponse(Booking booking) {
		if(booking==null) {
			return null;
		}
		return new BookingResponse(
				booking.getId(),
				booking.getBookingReference(), 
				booking.getPropertyId(),
				booking.getGuestId(),
				booking.getHostId(),
				booking.getCheckInDate(), 
				booking.getCheckOutDate(),
				booking.getGuestsCount(), 
				booking.getNightsCount(),
				booking.getNightlyRate(), 
				booking.getTotalAmount(),
				booking.getStatus(), 
				booking.getExpiresAt(), 
				booking.getCancellationReason(),
				booking.getCreatedAt(), 
				booking.getUpdatedAt());
	}
	
	public BookingSummaryResponse toSummary(Booking booking) {
		if(booking==null) {
			return null;
		}
		return new BookingSummaryResponse(
				booking.getId(), 
				booking.getBookingReference(),
				booking.getPropertyId(), 
				booking.getCheckInDate(), 
				booking.getCheckOutDate(),
				booking.getNightsCount(), 
				booking.getTotalAmount(), 
				booking.getStatus());
	}

}
