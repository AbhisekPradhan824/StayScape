package com.stayscape.booking.service;

import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.stayscape.booking.dto.BookingResponse;
import com.stayscape.booking.dto.BookingSummaryResponse;
import com.stayscape.booking.dto.CreateBookingRequest;
import com.stayscape.booking.entity.BookingStatus;

public interface BookingService {

  BookingResponse createHold(CreateBookingRequest request, String idempotencyKey);

  BookingResponse getById(Long bookingId);

  BookingResponse getByReference(String bookingReference);

  Page<BookingSummaryResponse> getGuestTrips(Long guestId, Pageable pageable);

  Page<BookingSummaryResponse> getHostBookings(
      Long hostId, BookingStatus status, Pageable pageable);

  BookingResponse confirmBooking(Long bookingId);

  BookingResponse cancelBooking(Long bookingId, String reason);
  
  int expirePendingBookings(Instant cutoff);

}
