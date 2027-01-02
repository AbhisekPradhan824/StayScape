package com.stayscape.booking.scheduler;

import java.time.Clock;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import com.stayscape.booking.service.OutboxRelayService;

@Component
@ConditionalOnProperty(
    name = "stayscape.booking.outbox-relay-enabled",
    havingValue = "true")
public class OutboxRelayScheduler {

  private static final Logger log = LoggerFactory.getLogger(OutboxRelayScheduler.class);

  private final OutboxRelayService outboxRelayService;
  private final Clock clock;

  public OutboxRelayScheduler(OutboxRelayService outboxRelayService, Clock clock) {
    this.outboxRelayService = outboxRelayService;
    this.clock = clock;
  }

  @Scheduled(fixedDelayString = "${stayscape.booking.outbox-relay-fixed-delay-ms:5000}")
  public void relayPendingEvents() {
    Instant ranAt = clock.instant();
    int publishedCount = outboxRelayService.publishPendingEvents();
    if (publishedCount > 0) {
      log.info("Published {} outbox events at {}", publishedCount, ranAt);
    }
  }
}
