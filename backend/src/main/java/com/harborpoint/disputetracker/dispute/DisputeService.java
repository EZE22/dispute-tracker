package com.harborpoint.disputetracker.dispute;

import com.harborpoint.disputetracker.transaction.CardTransactionRepository;
import java.time.Clock;
import org.springframework.stereotype.Service;

/**
 * Business rules for disputes: open one on a known transaction, and read one back by id.
 *
 * <p>Holds no HTTP or SQL details. It speaks to storage only through the two repositories, and it
 * signals "not found" with exceptions that the web layer later turns into 404 responses.
 */
@Service
public class DisputeService {

  private final DisputeRepository disputes;
  private final CardTransactionRepository transactions;
  // Injected instead of calling Instant.now() so tests can freeze time.
  private final Clock clock;

  /**
   * Spring calls this constructor and passes in the beans it needs.
   *
   * @param disputes where disputes are saved and read
   * @param transactions used only to check that a transaction exists
   * @param clock source of "now" for the opened time
   */
  public DisputeService(
      DisputeRepository disputes, CardTransactionRepository transactions, Clock clock) {
    this.disputes = disputes;
    this.transactions = transactions;
    this.clock = clock;
  }

  /**
   * Opens a new dispute on an existing card transaction.
   *
   * @param transactionId the disputed transaction
   * @param reason the customer's reason, already validated by the caller
   * @return the saved dispute, with its new id
   * @throws TransactionNotFoundException if no transaction has this id
   */
  public Dispute open(Long transactionId, String reason) {
    // Check first so the caller gets a clear 404, not a foreign key error from the database.
    // The foreign key still stays as the last line of defense.
    if (!transactions.existsById(transactionId)) {
      throw new TransactionNotFoundException(transactionId);
    }
    return disputes.save(Dispute.open(transactionId, reason, clock.instant()));
  }

  /**
   * Reads one dispute by its id.
   *
   * @param id the dispute id
   * @return the dispute
   * @throws DisputeNotFoundException if no dispute has this id
   */
  public Dispute get(Long id) {
    return disputes.findById(id).orElseThrow(() -> new DisputeNotFoundException(id));
  }
}
