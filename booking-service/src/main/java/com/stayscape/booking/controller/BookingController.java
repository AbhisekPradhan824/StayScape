package com.stayscape.booking.controller;

import java.net.URI;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.stayscape.booking.dto.BookingResponse;
import com.stayscape.booking.dto.BookingSummaryResponse;
import com.stayscape.booking.dto.CreateBookingRequest;
import com.stayscape.booking.entity.BookingStatus;
import com.stayscape.booking.service.BookingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {

	@Autowired
	private BookingService bookingService;
	
	public record CancelBookingRequest(String reason) {}
	
	@PostMapping
	public ResponseEntity<BookingResponse> createHold(@RequestHeader("Idempotency-Key") String idempotencyKey, @Valid @RequestBody CreateBookingRequest request){
		BookingResponse created  = bookingService.createHold(request, idempotencyKey);
		
		URI location = 
				ServletUriComponentsBuilder.fromCurrentRequest()
	            .path("/{id}")
	            .buildAndExpand(created.id())
	            .toUri();
	    return ResponseEntity.created(location).body(created);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<BookingResponse> getById(@PathVariable("id") Long id){
		BookingResponse response = bookingService.getById(id);
		
		return ResponseEntity.ok(response);
	}
	
	@GetMapping("/reference/{bookingReference}")
	public ResponseEntity<BookingResponse> getByReference(@PathVariable("bookingReference") String bookingReference){
		BookingResponse response = bookingService.getByReference(bookingReference);
		
		return ResponseEntity.ok(response);
	}
	
	@GetMapping("/my-trips")
	public ResponseEntity<Page<BookingSummaryResponse>> getGuestTrips(@PathVariable("guestId") Long guestId, @PageableDefault(size = 10, sort="createdAt", direction =Sort.Direction.DESC) Pageable pageable){
		Page<BookingSummaryResponse> response =bookingService.getGuestTrips(guestId, pageable);
		
		return ResponseEntity.ok(response);
	}
	
	@GetMapping("/host-bookings")
	public ResponseEntity<Page<BookingSummaryResponse>> getHostBookings(
			@RequestParam Long hostId, 
			@RequestParam(required = false) BookingStatus status,
			@PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
	          Pageable pageable){
		return ResponseEntity.ok(bookingService.getHostBookings(hostId, status, pageable));
	}
	
	@PostMapping("/{id}/confirm")
	  public ResponseEntity<BookingResponse> confirmBooking(@PathVariable Long id) {
	    return ResponseEntity.ok(bookingService.confirmBooking(id));
	  }
	

	  @PostMapping("/{id}/cancel")
	  public ResponseEntity<BookingResponse> cancelBooking(
	      @PathVariable Long id,
	      @RequestBody(required = false) CancelBookingRequest request) {
	    String reason = request != null ? request.reason() : null;
	    return ResponseEntity.ok(bookingService.cancelBooking(id, reason));
	  }
}
