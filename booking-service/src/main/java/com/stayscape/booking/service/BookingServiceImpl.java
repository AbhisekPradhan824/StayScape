package com.stayscape.booking.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.EnumSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stayscape.booking.dto.BookingMapper;
import com.stayscape.booking.dto.BookingResponse;
import com.stayscape.booking.dto.BookingSummaryResponse;
import com.stayscape.booking.dto.CreateBookingRequest;
import com.stayscape.booking.entity.Booking;
import com.stayscape.booking.entity.BookingStatus;
import com.stayscape.booking.entity.IdempotencyRecord;
import com.stayscape.booking.entity.IdempotencyStatus;
import com.stayscape.booking.entity.OutboxEvent;
import com.stayscape.booking.entity.OutboxStatus;
import com.stayscape.booking.exception.BookingConflictException;
import com.stayscape.booking.exception.BookingNotFoundException;
import com.stayscape.booking.exception.InvalidBookingStateException;
import com.stayscape.booking.repository.BookingRepository;
import com.stayscape.booking.repository.IdempotencyRepository;
import com.stayscape.booking.repository.OutboxEventRepository;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Service
public class BookingServiceImpl implements BookingService {

  private static final String AGGREGATE_TYPE_BOOKING = "BOOKING";
  private static final Set<BookingStatus> ACTIVE_HOLD_STATUSES =
      EnumSet.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);

  private final BookingRepository bookingRepository;
  private final IdempotencyRepository idempotencyRepository;
  private final OutboxEventRepository outboxEventRepository;
  private final PricingCalculator pricingCalculator;
  private final BookingMapper bookingMapper;
  private final ObjectMapper objectMapper;
  private final long holdTtlMinutes;
  private final long idempotencyTtlHours;
  
  @Value("${stayscape.booking.expiration-batch-size:200}")
  private int expirationBatchSize;

  public BookingServiceImpl(
      BookingRepository bookingRepository,
      IdempotencyRepository idempotencyRepository,
      OutboxEventRepository outboxEventRepository,
      PricingCalculator pricingCalculator,
      BookingMapper bookingMapper,
      ObjectMapper objectMapper,
      @Value("${stayscape.booking.hold-ttl-minutes:15}") long holdTtlMinutes,
      @Value("${stayscape.booking.idempotency-ttl-hours:24}") long idempotencyTtlHours) {
    this.bookingRepository = bookingRepository;
    this.idempotencyRepository = idempotencyRepository;
    this.outboxEventRepository = outboxEventRepository;
    this.pricingCalculator = pricingCalculator;
    this.bookingMapper = bookingMapper;
    this.objectMapper = objectMapper;
    this.holdTtlMinutes = holdTtlMinutes;
    this.idempotencyTtlHours = idempotencyTtlHours;
  }

  @Override
  @Transactional
  public BookingResponse createHold(CreateBookingRequest request, String idempotencyKey) {
    Objects.requireNonNull(request, "request must not be null");
    if (idempotencyKey == null || idempotencyKey.isBlank()) {
      throw new InvalidBookingStateException("Idempotency-Key header is required");
    }

    String normalizedKey = idempotencyKey.trim();
    String requestHash = computeRequestHash(request);
    Instant now = Instant.now();

    IdempotencyRecord existingRecord =
        idempotencyRepository
            .findByGuestIdAndIdempotencyKey(request.guestId(), normalizedKey)
            .orElse(null);

    if (existingRecord != null) {
      if (!existingRecord.getRequestHash().equals(requestHash)) {
        throw new BookingConflictException(
            "Idempotency-Key was already used with a different booking payload");
      }
      if (existingRecord.getStatus() == IdempotencyStatus.COMPLETED
          && existingRecord.getBookingId() != null) {
        return getById(existingRecord.getBookingId());
      }
      if (existingRecord.getStatus() == IdempotencyStatus.IN_PROGRESS) {
        throw new BookingConflictException(
            "A booking request with this Idempotency-Key is already in progress");
      }
    }

    PricingCalculator.PricingBreakdown pricing =
        pricingCalculator.calculate(
            request.checkInDate(), request.checkOutDate(), request.nightlyRate());

    List<Booking> conflicts =
        bookingRepository.findOverlappingBookingsForUpdate(
            request.propertyId(),
            ACTIVE_HOLD_STATUSES,
            request.checkInDate(),
            request.checkOutDate(),
            now);

    if (!conflicts.isEmpty()) {
      throw new BookingConflictException(
          "Requested dates overlap with an existing active booking or hold");
    }

    IdempotencyRecord idempotencyRecord =
        existingRecord != null ? existingRecord : new IdempotencyRecord();
    idempotencyRecord.setGuestId(request.guestId());
    idempotencyRecord.setIdempotencyKey(normalizedKey);
    idempotencyRecord.setRequestHash(requestHash);
    idempotencyRecord.setStatus(IdempotencyStatus.IN_PROGRESS);
    idempotencyRecord.setExpiresAt(now.plus(Duration.ofHours(idempotencyTtlHours)));
    idempotencyRepository.save(idempotencyRecord);

    Booking booking = new Booking();
    booking.setBookingReference(generateBookingReference());
    booking.setPropertyId(request.propertyId());
    booking.setGuestId(request.guestId());
    booking.setHostId(request.hostId());
    booking.setCheckInDate(request.checkInDate());
    booking.setCheckOutDate(request.checkOutDate());
    booking.setGuestsCount(request.guestsCount());
    booking.setNightsCount(pricing.nightsCount());
    booking.setNightlyRate(pricing.nightlyRate());
    booking.setTotalAmount(pricing.totalAmount());
    booking.setStatus(BookingStatus.PENDING);
    booking.setExpiresAt(now.plus(Duration.ofMinutes(holdTtlMinutes)));

    Booking savedBooking = bookingRepository.save(booking);

    idempotencyRecord.setBookingId(savedBooking.getId());
    idempotencyRecord.setStatus(IdempotencyStatus.COMPLETED);
    idempotencyRepository.save(idempotencyRecord);

    appendOutboxEvent(savedBooking, "BookingCreated", null);

    return bookingMapper.toResponse(savedBooking);
  }

  @Override
  @Transactional(readOnly = true)
  public BookingResponse getById(Long bookingId) {
    Booking booking =
        bookingRepository
            .findById(bookingId)
            .orElseThrow(() -> BookingNotFoundException.byId(bookingId));
    return bookingMapper.toResponse(booking);
  }

  @Override
  @Transactional(readOnly = true)
  public BookingResponse getByReference(String bookingReference) {
    Booking booking =
        bookingRepository
            .findByBookingReference(bookingReference)
            .orElseThrow(() -> BookingNotFoundException.byReference(bookingReference));
    return bookingMapper.toResponse(booking);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<BookingSummaryResponse> getGuestTrips(Long guestId, Pageable pageable) {
    return bookingRepository.findByGuestId(guestId, pageable).map(bookingMapper::toSummary);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<BookingSummaryResponse> getHostBookings(
      Long hostId, BookingStatus status, Pageable pageable) {
    return bookingRepository
        .findByHostIdAndOptionalStatus(hostId, status, pageable)
        .map(bookingMapper::toSummary);
  }

  @Override
  @Transactional
  public BookingResponse confirmBooking(Long bookingId) {
    Booking booking =
        bookingRepository
            .findById(bookingId)
            .orElseThrow(() -> BookingNotFoundException.byId(bookingId));

    if (booking.getStatus() == BookingStatus.CONFIRMED) {
      return bookingMapper.toResponse(booking);
    }
    if (booking.getStatus() != BookingStatus.PENDING) {
      throw new InvalidBookingStateException(
          "Only PENDING bookings can be confirmed; current status: " + booking.getStatus());
    }
    if (booking.getExpiresAt() != null && !booking.getExpiresAt().isAfter(Instant.now())) {
      throw new InvalidBookingStateException("Booking hold has expired and cannot be confirmed");
    }

    booking.setStatus(BookingStatus.CONFIRMED);
    booking.setExpiresAt(null);
    Booking savedBooking = bookingRepository.save(booking);

    appendOutboxEvent(savedBooking, "BookingConfirmed", null);

    return bookingMapper.toResponse(savedBooking);
  }

  @Override
  @Transactional
  public BookingResponse cancelBooking(Long bookingId, String reason) {
    Booking booking =
        bookingRepository
            .findById(bookingId)
            .orElseThrow(() -> BookingNotFoundException.byId(bookingId));

    if (booking.getStatus() == BookingStatus.CANCELLED) {
    	throw new InvalidBookingStateException("Booking is already cancelled");
    }
    if (booking.getStatus() == BookingStatus.EXPIRED) {
      throw new InvalidBookingStateException("Expired bookings cannot be cancelled");
    }

    String normalizedReason =
        (reason == null || reason.isBlank()) ? "Cancelled by user" : reason.trim();

    booking.setStatus(BookingStatus.CANCELLED);
    booking.setCancellationReason(normalizedReason);
    booking.setExpiresAt(null);
    Booking savedBooking = bookingRepository.save(booking);

    appendOutboxEvent(savedBooking, "BookingCancelled", normalizedReason);

    return bookingMapper.toResponse(savedBooking);
  }

  private void appendOutboxEvent(Booking booking, String eventType, String reason) {
    Map<String, Object> payload = new LinkedHashMap<>();
    payload.put("bookingId", booking.getId());
    payload.put("bookingReference", booking.getBookingReference());
    payload.put("propertyId", booking.getPropertyId());
    payload.put("guestId", booking.getGuestId());
    payload.put("hostId", booking.getHostId());
    payload.put("checkInDate", booking.getCheckInDate().toString());
    payload.put("checkOutDate", booking.getCheckOutDate().toString());
    payload.put("totalAmount", booking.getTotalAmount());
    payload.put("status", booking.getStatus().name());
    if (reason != null) {
      payload.put("reason", reason);
    }

    OutboxEvent event = new OutboxEvent();
    event.setAggregateType(AGGREGATE_TYPE_BOOKING);
    event.setAggregateId(String.valueOf(booking.getId()));
    event.setEventType(eventType);
    event.setPayload(toJson(payload));
    event.setStatus(OutboxStatus.PENDING);
    event.setRetryCount(0);

    outboxEventRepository.save(event);
  }

  private String toJson(Map<String, Object> payload) {
    try {
      return objectMapper.writeValueAsString(payload);
    } catch (JacksonException ex) {
      throw new IllegalStateException("Failed to serialize outbox event payload", ex);
    }
  }

  private String computeRequestHash(CreateBookingRequest request) {
    String canonical =
        String.join(
            "|",
            String.valueOf(request.propertyId()),
            String.valueOf(request.guestId()),
            String.valueOf(request.hostId()),
            String.valueOf(request.checkInDate()),
            String.valueOf(request.checkOutDate()),
            String.valueOf(request.guestsCount()),
            request.nightlyRate() != null ? request.nightlyRate().stripTrailingZeros().toPlainString() : "");

    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] hashed = digest.digest(canonical.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(hashed);
    } catch (NoSuchAlgorithmException ex) {
      throw new IllegalStateException("SHA-256 algorithm not available", ex);
    }
  }

  private String generateBookingReference() {
    String shortCode = UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
    return "BK-" + shortCode;
  }
  
  
  @Override
  @Transactional
  public int expirePendingBookings(Instant cutoff) {
    List<Booking> expiredBookings =
        bookingRepository.findExpiredBookings(
            BookingStatus.PENDING, cutoff, PageRequest.of(0, expirationBatchSize));

    if (expiredBookings.isEmpty()) {
      return 0;
    }

    for (Booking booking : expiredBookings) {
      booking.setStatus(BookingStatus.EXPIRED);
      booking.setExpiresAt(null);
      Booking savedBooking = bookingRepository.save(booking);

      appendOutboxEvent(savedBooking, "BookingExpired", "Hold TTL expired");
    }

    return expiredBookings.size();
  }


  
}
