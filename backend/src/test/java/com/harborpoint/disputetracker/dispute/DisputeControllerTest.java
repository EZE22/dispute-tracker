package com.harborpoint.disputetracker.dispute;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Web layer tests for POST /api/disputes and GET /api/disputes/{id}.
 *
 * <p>What it protects: the HTTP contract a client depends on. That means status codes, the Location
 * header, JSON field names, and error bodies in the standard Problem Details format (RFC 9457).
 *
 * <p>A reader might get wrong: no database runs here. The service is a Mockito stand-in, so these
 * tests prove how the controller reacts to each service answer, not that data is really stored.
 */
@WebMvcTest(DisputeController.class)
class DisputeControllerTest {

  private static final Instant OPENED_AT = Instant.parse("2026-12-09T12:00:00Z");
  private static final String PROBLEM_JSON = "application/problem+json";

  @Autowired private MockMvc mockMvc;

  // Replaces the real DisputeService bean with a Mockito double for every test in this class.
  @MockitoBean private DisputeService service;

  // Protects: a valid request returns 201, a Location header pointing at the new dispute,
  // and the saved dispute as JSON.
  @Test
  void createsDispute() throws Exception {
    when(service.open(1L, "I did not make this purchase")).thenReturn(savedDispute(5L));

    mockMvc
        .perform(
            post("/api/disputes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"transactionId": 1, "reason": "I did not make this purchase"}
                    """))
        .andExpect(status().isCreated())
        .andExpect(header().string("Location", "http://localhost/api/disputes/5"))
        .andExpect(jsonPath("$.id").value(5))
        .andExpect(jsonPath("$.transactionId").value(1))
        .andExpect(jsonPath("$.reason").value("I did not make this purchase"))
        .andExpect(jsonPath("$.status").value("OPEN"))
        .andExpect(jsonPath("$.openedAt").value("2026-12-09T12:00:00Z"));
  }

  // Protects: a blank reason is refused with 400 at the boundary, before the service runs.
  @Test
  void rejectsBlankReason() throws Exception {
    mockMvc
        .perform(
            post("/api/disputes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"transactionId": 1, "reason": "   "}
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentType(PROBLEM_JSON));
    verify(service, never()).open(anyLong(), any());
  }

  // Protects: a request with no transactionId is refused with 400, before the service runs.
  @Test
  void rejectsMissingTransactionId() throws Exception {
    mockMvc
        .perform(
            post("/api/disputes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"reason": "I did not make this purchase"}
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentType(PROBLEM_JSON));
    verify(service, never()).open(any(), any());
  }

  // Protects: broken JSON gets a clean 400 Problem Details body, not a 500 or a stack trace.
  @Test
  void rejectsMalformedJson() throws Exception {
    mockMvc
        .perform(post("/api/disputes").contentType(MediaType.APPLICATION_JSON).content("{not json"))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentType(PROBLEM_JSON));
  }

  // Protects: a dispute on an unknown transaction returns 404 with a message naming the id.
  @Test
  void returns404ForUnknownTransaction() throws Exception {
    when(service.open(999L, "I did not make this purchase"))
        .thenThrow(new TransactionNotFoundException(999L));

    mockMvc
        .perform(
            post("/api/disputes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"transactionId": 999, "reason": "I did not make this purchase"}
                    """))
        .andExpect(status().isNotFound())
        .andExpect(content().contentType(PROBLEM_JSON))
        .andExpect(jsonPath("$.detail").value("Card transaction 999 was not found"));
  }

  // Protects: reading an existing dispute returns 200 and its JSON.
  @Test
  void readsDispute() throws Exception {
    when(service.get(5L)).thenReturn(savedDispute(5L));

    mockMvc
        .perform(get("/api/disputes/5"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(5))
        .andExpect(jsonPath("$.status").value("OPEN"));
  }

  // Protects: an unknown dispute id returns 404 with a message naming the id.
  @Test
  void returns404ForUnknownDispute() throws Exception {
    when(service.get(42L)).thenThrow(new DisputeNotFoundException(42L));

    mockMvc
        .perform(get("/api/disputes/42"))
        .andExpect(status().isNotFound())
        .andExpect(content().contentType(PROBLEM_JSON))
        .andExpect(jsonPath("$.detail").value("Dispute 42 was not found"));
  }

  // Protects: a reason longer than the 1000 character database column is refused with 400 at
  // the boundary. Without this rule the database would reject it and the client would get a 500.
  @Test
  void rejectsReasonOver1000Characters() throws Exception {
    String tooLong = "x".repeat(1001);

    mockMvc
        .perform(
            post("/api/disputes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"transactionId\": 1, \"reason\": \"" + tooLong + "\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentType(PROBLEM_JSON));
    verify(service, never()).open(any(), any());
  }

  /**
   * Builds a dispute that looks saved. The database normally sets the id, and the entity has no
   * setter on purpose, so this test-only helper sets the private field directly.
   */
  private static Dispute savedDispute(Long id) {
    Dispute dispute = Dispute.open(1L, "I did not make this purchase", OPENED_AT);
    ReflectionTestUtils.setField(dispute, "id", id);
    return dispute;
  }
}
