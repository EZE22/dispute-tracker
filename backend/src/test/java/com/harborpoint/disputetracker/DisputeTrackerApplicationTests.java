package com.harborpoint.disputetracker;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
// @Import adds the shared Testcontainers setup, so this test gets a real
// PostgreSQL database instead of failing with "no suitable driver class".
@Import(TestcontainersConfiguration.class)
class DisputeTrackerApplicationTests {

  @Test
  void contextLoads() {}
}
