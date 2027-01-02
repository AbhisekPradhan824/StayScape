package com.stayscape.booking.service;

import com.stayscape.booking.entity.OutboxEvent;
import com.stayscape.booking.entity.OutboxStatus;
import com.stayscape.booking.repository.OutboxEventRepository;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OutboxRelayServiceImpl implements OutboxRelayService {

  private static final Logger log = LoggerFactory.getLogger(OutboxRelayServiceImpl.class);

  private final OutboxEventRepository outboxEventRepository;
  private final KafkaTemplate<String, String> kafkaTemplate;
  private final Clock clock;
  private final String topic;
  private final int batchSize;
  private final int maxRetries;

  public OutboxRelayServiceImpl(
      OutboxEventRepository outboxEventRepository,
      Clock clock,
      KafkaTemplate<String, String> kafkaTemplate,
      @Value("${stayscape.booking.events.topic:booking.events}") 
      String topic,
      @Value("${stayscape.booking.outbox-relay-batch-size:50}") 
      int batchSize,
      @Value("${stayscape.booking.outbox-max-retries:5}") 
     int maxRetries) {
	  
    this.outboxEventRepository = outboxEventRepository;
    this.clock = clock;
    this.kafkaTemplate = kafkaTemplate;
    this.topic = topic;
    this.batchSize = batchSize;
    this.maxRetries = maxRetries;
    
  }

  @Override
  @Transactional
  public int publishPendingEvents() {
    List<OutboxEvent> candidates =
        outboxEventRepository.findEligibleForPublish(
            OutboxStatus.PENDING, maxRetries, PageRequest.of(0, batchSize));

    if (candidates.isEmpty()) {
      return 0;
    }

    List<Long> sortedIds =
        candidates.stream().map(OutboxEvent::getId).sorted().toList();

    List<OutboxEvent> lockedEvents = outboxEventRepository.findAllByIdForUpdate(sortedIds);
    int publishedCount = 0;

    for (OutboxEvent event : lockedEvents) {
      ProducerRecord<String, String> record =
          new ProducerRecord<>(
              topic, String.valueOf(event.getAggregateId()), event.getPayload());

      record.headers().add("eventId", bytes(event.getId()));
      record.headers().add("eventType", bytes(event.getEventType()));
      record.headers().add("aggregateType", bytes(event.getAggregateType()));

      try {
        kafkaTemplate.send(record).get();
        event.setStatus(OutboxStatus.PUBLISHED);
        event.setPublishedAt(Instant.now(clock));
        publishedCount++;
      } catch (InterruptedException ex) {
        Thread.currentThread().interrupt();
        recordFailure(event, ex);
      } catch (Exception ex) {
        recordFailure(event, ex);
      }
    }

    return publishedCount;
  }

  private void recordFailure(OutboxEvent event, Exception ex) {
    int nextRetry = event.getRetryCount() + 1;
    event.setRetryCount(nextRetry);
    if (nextRetry >= maxRetries) {
      event.setStatus(OutboxStatus.FAILED);
    }
    log.warn(
        "Failed to publish outbox event id={} retryCount={}",
        event.getId(),
        nextRetry,
        ex);
  }

  private byte[] bytes(Object value) {
    return value == null
        ? new byte[0]
        : value.toString().getBytes(StandardCharsets.UTF_8);
  }
}
