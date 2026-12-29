package com.stayscape.booking.entity;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "idempotency_records",
    uniqueConstraints = @UniqueConstraint(name = "uk_idempotency_guest_key", columnNames = {"guest_id", "idempotency_key"}))
@Getter
@Setter 
@NoArgsConstructor(access = AccessLevel.PUBLIC)

public class IdempotencyRecord {

  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) 
  private Long id;
  @Column(name = "guest_id", nullable = false) 
  private Long guestId;
  @Column(name = "idempotency_key", nullable = false, length = 128) 
  private String idempotencyKey;
  @Column(name = "request_hash", nullable = false, length = 64) 
  private String requestHash;
  @Column(name = "booking_id") 
  private Long bookingId;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false, length = 24) 
  private IdempotencyStatus status;
  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false) 
  private Instant createdAt;
  @Column(name = "expires_at", nullable = false) 
  private Instant expiresAt;
}