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
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "outbox_events",
    indexes = @Index(name = "idx_outbox_status_created", columnList = "status,created_at"))
@Getter 
@Setter 
@NoArgsConstructor

public class OutboxEvent {

  @Id 
  @GeneratedValue(strategy = GenerationType.IDENTITY) 
  private Long id;
  @Column(name = "aggregate_type", nullable = false, length = 64) 
  private String aggregateType;
  @Column(name = "aggregate_id", nullable = false, length = 128) 
  private String aggregateId;
  @Column(name = "event_type", nullable = false, length = 64) 
  private String eventType;
  @Column(name = "payload", nullable = false, columnDefinition = "JSON") 
  private String payload;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false, length = 24) 
  private OutboxStatus status;

  @Column(name = "retry_count", nullable = false) 
  private int retryCount = 0;

  @CreationTimestamp 
  @Column(name = "created_at", nullable = false, updatable = false) 
  private Instant createdAt;
  @Column(name = "published_at") 
  private Instant publishedAt;
}