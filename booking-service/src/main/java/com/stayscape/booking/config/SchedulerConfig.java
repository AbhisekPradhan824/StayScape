package com.stayscape.booking.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SchedulerConfig {

  @Bean
  Clock clock() {
    return Clock.systemUTC();
  }
}
