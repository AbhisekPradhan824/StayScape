package com.stayscape.booking.exception;

public class BookingNotFoundException extends RuntimeException {
	public BookingNotFoundException(String message) {
		super(message);
	}
	
	public static BookingNotFoundException byId(Long id) {
		return new BookingNotFoundException("Booking not found with id :: "+id);
	}
	
	public static BookingNotFoundException byReference(String bookingReference) {
		return new BookingNotFoundException("Booking not found with reference :: "+bookingReference);
	}
}
