package com.stayscape.booking.scheduler;

import com.stayscape.booking.service.BookingService;
import java.time.Clock;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        prefix = "stayscape.booking",
        name = "expiration-enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class BookingExpirationScheduler {

    private static final Logger log = LoggerFactory.getLogger(BookingExpirationScheduler.class);

    private final BookingService bookingService;
    private final Clock clock;

    public BookingExpirationScheduler(BookingService bookingService, Clock clock) {
        this.bookingService = bookingService;
        this.clock = clock;
    }

    @Scheduled(fixedDelayString = "${stayscape.booking.expiration-fixed-delay-ms:60000}")
    public void expirePendingBookings() {
        Instant cutoff = clock.instant();
        int expiredCount = bookingService.expirePendingBookings(cutoff);
        if (expiredCount > 0) {
            log.info("Expired {} pending bookings at {}", expiredCount, cutoff);
        }
    }
}
