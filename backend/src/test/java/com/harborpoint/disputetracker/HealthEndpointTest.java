package com.harborpoint.disputetracker;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Web layer test for the health endpoint at GET /actuator/health.
 *
 * <p>What it protects: Docker health checks, load balancers and on call engineers all ask this
 * endpoint "is the app alive?". If a future change breaks the endpoint or the app fails to start,
 * this test fails first.
 *
 * <p>How it works: MockMvc sends a fake HTTP request straight into Spring's web layer. No real
 * server starts and no network port is opened, so the test is fast and cannot clash with anything
 * else running on the machine.
 *
 * <p>A reader might get wrong: this is not a real network call. It proves the app's wiring and
 * response, not that a firewall or Docker port is open.
 */
// @SpringBootTest starts the whole application context (every bean and
// all configuration), the same way the real app starts. If startup fails,
// this test fails too.
@SpringBootTest
// @AutoConfigureMockMvc creates a MockMvc object we can inject below.
// In Spring Boot 4 this annotation lives in the spring-boot-webmvc-test
// module, which is why the import path includes "webmvc.test".
@AutoConfigureMockMvc
// @Import adds the shared Testcontainers setup, so this test gets a real
// PostgreSQL database instead of failing with "no suitable driver class".
@Import(TestcontainersConfiguration.class)
class HealthEndpointTest {

  // MockMvc is a test tool that "pretends to be a browser": it sends
  // requests to our controllers and lets us check the responses.
  // @Autowired asks Spring to hand us the instance it created.
  @Autowired private MockMvc mockMvc;

  /**
   * Protects: GET /actuator/health answers HTTP 200 with status "UP" when the application has
   * started correctly.
   */
  @Test
  void healthEndpointReportsUp() throws Exception {
    // Send GET /actuator/health into the app.
    mockMvc
        .perform(get("/actuator/health"))
        // Expect HTTP 200 OK. A 503 would mean a component is DOWN;
        // a 404 would mean the actuator endpoint is not exposed.
        .andExpect(status().isOk())
        // Read the JSON body and check the "status" field.
        // "$" means the root of the JSON, so "$.status" is the
        // top level status field, for example {"status":"UP"}.
        .andExpect(jsonPath("$.status").value("UP"));
  }
}
