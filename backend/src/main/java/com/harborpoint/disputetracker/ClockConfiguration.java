package com.harborpoint.disputetracker;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Provides the app-wide Clock, so code asks for "now" in one swappable place. */
@Configuration(proxyBeanMethods = false)
public class ClockConfiguration {

  /**
   * The real clock, in UTC so stored times never depend on the server's time zone.
   *
   * @return the system clock in UTC
   */
  @Bean
  public Clock clock() {
    return Clock.systemUTC();
  }
}
