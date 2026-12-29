package com.stayscape.booking.repository;

import com.stayscape.booking.entity.OutboxEvent;
import com.stayscape.booking.entity.OutboxStatus;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {

  List<OutboxEvent> findByStatusOrderByCreatedAtAsc(OutboxStatus status, Pageable pageable);

  @Query(
      """
      SELECT e FROM OutboxEvent e
      WHERE e.status = :status
        AND e.retryCount < :maxRetries
      ORDER BY e.createdAt ASC
      """)
  List<OutboxEvent> findEligibleForPublish(
      @Param("status") OutboxStatus status,
      @Param("maxRetries") int maxRetries,
      Pageable pageable);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query(
      """
      SELECT e FROM OutboxEvent e
      WHERE e.id IN :ids
      """)
  List<OutboxEvent> findAllByIdForUpdate(@Param("ids") List<Long> ids);

  long deleteByStatusAndPublishedAtBefore(OutboxStatus status, Instant cutoff);
}