package com.stayscape.booking.repository;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.stayscape.booking.entity.Booking;
import com.stayscape.booking.entity.BookingStatus;

import jakarta.persistence.LockModeType;

public interface BookingRepository extends JpaRepository<Booking, Long> {
	Optional<Booking> findByBookingReference(String bookingReference);
	Page<Booking> findByGuestId(Long guestId, Pageable pageable);
	
	@Query("""
			SELECT b FROM Booking b
			 WHERE b.hostId=:hostId 
			 AND (:status IS NULL OR b.status=:status)
			""")
	Page<Booking> findByHostIdAndOptionalStatus(@Param("hostId")Long hostId, 
						@Param("status")BookingStatus status, 
						Pageable pageable);
	
	@Query("""
			SELECT b from Booking b
			where b.propertyId = :propertyId
			AND  b.status IN :activeStatuses
			AND  b.checkInDate < :checkOutDate
			AND b.checkOutDate > :checkInDate
			AND (b.status <> com.stayscape.booking.entity.BookingStatus.PENDING
             OR b.expiresAt IS NULL
             OR b.expiresAt > :now)
			""")
	List<Booking> findOverlappingBookings(
			@Param("propertyId") Long propertyId,
			@Param("activeStatuses")Collection<BookingStatus> activeStatuses,
			@Param("checkInDate") LocalDate checkInDate,
			@Param("checkOutDate") LocalDate checkOutDate,
			@Param("now") Instant now);
	
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
			SELECT b FROM Booking b
      WHERE b.propertyId = :propertyId
        AND b.status IN :activeStatuses
        AND b.checkInDate < :checkOutDate
        AND b.checkOutDate > :checkInDate
        AND (b.status <> com.stayscape.booking.entity.BookingStatus.PENDING
             OR b.expiresAt IS NULL
             OR b.expiresAt > :now)
			""")
	List<Booking> findOverlappingBookingsForUpdate(
			@Param("propertyId") Long propertyId,
		      @Param("activeStatuses") Collection<BookingStatus> activeStatuses,
		      @Param("checkInDate") LocalDate checkInDate,
		      @Param("checkOutDate") LocalDate checkOutDate,
		      @Param("now") Instant now);
	
	@Query("""
	        SELECT b FROM Booking b
	        WHERE b.status = :status
	          AND b.expiresAt IS NOT NULL
	          AND b.expiresAt <= :cutoff
	        ORDER BY b.expiresAt ASC
	        """)
	List<Booking> findExpiredBookings(
	        @Param("status") BookingStatus status,
	        @Param("cutoff") Instant cutoff,
	        Pageable pageable);

	
	
}
