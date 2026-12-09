package com.harborpoint.disputetracker.transaction;

import static org.assertj.core.api.Assertions.assertThat;

import com.harborpoint.disputetracker.TestcontainersConfiguration;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

/**
 * Proves the repository reads the synthetic transactions seeded by Flyway migration V2.
 *
 * <p>@DataJpaTest starts only the data layer (entities, repositories, Flyway), not the web layer,
 * so it is faster than @SpringBootTest. Each test runs in a transaction that is rolled back.
 *
 * <p>A reader might get wrong: replace = NONE is required. Without it, Spring would swap our real
 * PostgreSQL for an in-memory database, and we would test the wrong database.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class CardTransactionRepositoryTest {

  @Autowired private CardTransactionRepository repository;

  /** Protects: every environment starts with exactly the 5 seeded transactions. */
  @Test
  void seedDataContainsFiveTransactions() {
    assertThat(repository.count()).isEqualTo(5);
  }

  /**
   * Protects: a seeded row maps correctly into a CardTransaction object, field by field. Id 1 is
   * safe to rely on because every test database is fresh and V2 inserts rows in a fixed order.
   */
  @Test
  void findByIdReturnsSeededTransaction() {
    CardTransaction transaction = repository.findById(1L).orElseThrow();

    assertThat(transaction.getMerchantName()).isEqualTo("Harbor Cafe");
    assertThat(transaction.getCardLastFour()).isEqualTo("4821");
    // isEqualByComparingTo ignores scale, so 42.5 and 42.50 count as equal.
    assertThat(transaction.getAmount()).isEqualByComparingTo(new BigDecimal("42.50"));
    assertThat(transaction.getCurrency()).isEqualTo("USD");
    // The id matches what we asked for.
    assertThat(transaction.getId()).isEqualTo(1L);
    // TIMESTAMPTZ to Instant must keep the exact moment, with no time zone shift.
    assertThat(transaction.getTransactedAt()).isEqualTo(Instant.parse("2026-11-02T08:15:00Z"));
    // created_at is filled by the database default now(), never by our code.
    assertThat(transaction.getCreatedAt()).isNotNull();
  }

  /** Protects: an unknown id returns an empty Optional instead of throwing or returning null. */
  @Test
  void findByIdReturnsEmptyForUnknownId() {
    assertThat(repository.findById(999L)).isEmpty();
  }
}
