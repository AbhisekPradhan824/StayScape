package com.stayscape.booking.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "bookings",
    indexes = {
      @Index(name = "idx_bookings_overlap", columnList = "property_id,status,check_in_date,check_out_date"),
      @Index(name = "idx_bookings_expiry", columnList = "status,expires_at"),
      @Index(name = "idx_bookings_guest", columnList = "guest_id,created_at"),
      @Index(name = "idx_bookings_host", columnList = "host_id,created_at")
    })
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Booking {

  @Id 
  @GeneratedValue(strategy = GenerationType.IDENTITY) 
  private Long id;

  @EqualsAndHashCode.Include
  @Column(name = "booking_reference", nullable = false, unique = true, length = 64)
  private String bookingReference;

  @Column(name = "property_id", nullable = false) 
  private Long propertyId;
  
  @Column(name = "guest_id", nullable = false) 
  private Long guestId;
  @Column(name = "host_id", nullable = false) 
  private Long hostId;

  @Column(name = "check_in_date", nullable = false) 
  private LocalDate checkInDate;
  @Column(name = "check_out_date", nullable = false) 
  private LocalDate checkOutDate;
  @Column(name = "guests_count", nullable = false) 
  private Integer guestsCount;

  @Column(name = "nightly_rate", nullable = false, precision = 10, scale = 2) 
  private BigDecimal nightlyRate;
  @Column(name = "total_amount", nullable = false, precision = 10, scale = 2) 
  private BigDecimal totalAmount;
  @Column(name = "nights_count", nullable = false) 
  private Integer nightsCount;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false, length = 24) 
  private BookingStatus status;

  @Column(name = "expires_at") 
  private Instant expiresAt;
  @Column(name = "cancellation_reason", length = 500) 
  private String cancellationReason;

  @Version @Column(name = "version", nullable = false) 
  private Long version;

  @CreationTimestamp @Column(name = "created_at", nullable = false, updatable = false) 
  private Instant createdAt;
  @UpdateTimestamp @Column(name = "updated_at", nullable = false) 
  private Instant updatedAt;
}