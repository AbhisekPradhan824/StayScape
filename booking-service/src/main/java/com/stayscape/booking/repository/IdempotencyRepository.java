package com.stayscape.booking.repository;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import com.stayscape.booking.entity.IdempotencyRecord;
import com.stayscape.booking.entity.IdempotencyStatus;

public interface IdempotencyRepository extends JpaRepository<IdempotencyRecord, Long> {
	
	Optional<IdempotencyRecord> findByGuestIdAndIdempotencyKey(Long guestId, String idempotencyKey);
	@Transactional
	@Modifying
	long deleteByExpiresAtBeforeAndStatusNot(Instant cutoff, IdempotencyStatus status);
	

}
