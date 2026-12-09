package com.harborpoint.disputetracker.dispute;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.harborpoint.disputetracker.transaction.CardTransactionRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for DisputeService. No Spring and no database: both repositories are Mockito test
 * doubles that return scripted answers, so these tests only check the service's own decisions.
 */
class DisputeServiceTest {

  // A frozen "now". Every dispute opened in these tests gets exactly this time.
  private static final Instant NOW = Instant.parse("2026-12-09T12:00:00Z");

  private DisputeRepository disputes;
  private CardTransactionRepository transactions;
  private DisputeService service;

  // Runs before every test, so each test starts with fresh mocks and no leftover script.
  @BeforeEach
  void setUp() {
    disputes = mock(DisputeRepository.class);
    transactions = mock(CardTransactionRepository.class);
    service = new DisputeService(disputes, transactions, Clock.fixed(NOW, ZoneOffset.UTC));
  }

  // Protects: a dispute on a real transaction is saved as OPEN, stamped with the clock's time.
  @Test
  void opensDisputeForExistingTransaction() {
    when(transactions.existsById(1L)).thenReturn(true);
    // Script save() to hand back the dispute it was given, the way a real repository would.
    when(disputes.save(any(Dispute.class))).thenAnswer(call -> call.getArgument(0));

    Dispute saved = service.open(1L, "I did not make this purchase");

    assertThat(saved.getTransactionId()).isEqualTo(1L);
    assertThat(saved.getReason()).isEqualTo("I did not make this purchase");
    assertThat(saved.getStatus()).isEqualTo(DisputeStatus.OPEN);
    assertThat(saved.getOpenedAt()).isEqualTo(NOW);
  }

  // Protects: an unknown transaction is refused with a clear error and nothing is saved.
  @Test
  void refusesDisputeForUnknownTransaction() {
    when(transactions.existsById(999L)).thenReturn(false);

    assertThatThrownBy(() -> service.open(999L, "I did not make this purchase"))
        .isInstanceOf(TransactionNotFoundException.class)
        .hasMessageContaining("999");
    // The important half: the service stopped before touching the dispute table.
    verify(disputes, never()).save(any());
  }

  // Protects: reading an existing dispute returns that dispute unchanged.
  @Test
  void findsExistingDispute() {
    Dispute dispute = Dispute.open(1L, "I did not make this purchase", NOW);
    when(disputes.findById(7L)).thenReturn(Optional.of(dispute));

    assertThat(service.get(7L)).isSameAs(dispute);
  }

  // Protects: an unknown dispute id gives a clear "not found" error, not a null.
  @Test
  void reportsUnknownDispute() {
    when(disputes.findById(42L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.get(42L))
        .isInstanceOf(DisputeNotFoundException.class)
        .hasMessageContaining("42");
  }
}
