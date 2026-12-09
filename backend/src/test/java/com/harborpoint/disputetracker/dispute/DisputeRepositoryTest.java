package com.harborpoint.disputetracker.dispute;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.harborpoint.disputetracker.TestcontainersConfiguration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

/**
 * Proves disputes are stored and read back correctly in real PostgreSQL, and that the database
 * itself rejects a dispute for a transaction that does not exist.
 *
 * <p>A reader might get wrong: the service will also check that the transaction exists. The foreign
 * key tested here is a second safety net, so bad data cannot get in even if code has a bug.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class DisputeRepositoryTest {

  // A fixed moment, so assertions do not depend on when the test runs.
  private static final Instant OPENED_AT = Instant.parse("2026-12-01T14:00:00Z");

  @Autowired private DisputeRepository repository;

  /** Protects: a new dispute is saved with status OPEN and reads back field by field. */
  @Test
  void savesNewDisputeAndReadsItBack() {
    // Transaction 1 is Harbor Cafe from the V2 seed data.
    Dispute saved =
        repository.saveAndFlush(Dispute.open(1L, "I did not make this purchase", OPENED_AT));

    Dispute found = repository.findById(saved.getId()).orElseThrow();

    assertThat(found.getTransactionId()).isEqualTo(1L);
    assertThat(found.getReason()).isEqualTo("I did not make this purchase");
    assertThat(found.getStatus()).isEqualTo(DisputeStatus.OPEN);
    assertThat(found.getOpenedAt()).isEqualTo(OPENED_AT);
  }

  /** Protects: the foreign key stops a dispute that points at a missing transaction. */
  @Test
  void databaseRejectsDisputeForUnknownTransaction() {
    // saveAndFlush sends the INSERT now, so PostgreSQL checks the foreign key inside this test.
    assertThatThrownBy(
            () -> repository.saveAndFlush(Dispute.open(999L, "Unknown transaction", OPENED_AT)))
        .isInstanceOf(DataIntegrityViolationException.class);
  }
}
