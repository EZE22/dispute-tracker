package com.harborpoint.disputetracker.dispute;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Objects;

/**
 * A support agent's dispute against one card transaction.
 *
 * <p>Stores the transaction id as a plain number, not a linked CardTransaction object. That keeps
 * this class simple and avoids hidden extra queries. The database foreign key still guarantees the
 * transaction exists.
 */
@Entity
@Table(name = "dispute")
public class Dispute {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "transaction_id", nullable = false)
  private Long transactionId;

  @Column(name = "reason", length = 1000, nullable = false)
  private String reason;

  // STRING stores "OPEN", not 0. The default (ORDINAL) breaks if the enum order ever changes.
  @Enumerated(EnumType.STRING)
  @Column(name = "status", length = 20, nullable = false)
  private DisputeStatus status;

  @Column(name = "opened_at", nullable = false)
  private Instant openedAt;

  /** Required by JPA to build objects from rows. Not for application code. */
  protected Dispute() {}

  // Private: callers must go through open(), which has already checked the inputs.
  // Kept next to the JPA constructor because Checkstyle wants all constructors grouped.
  private Dispute(Long transactionId, String reason, Instant openedAt) {
    this.transactionId = transactionId;
    this.reason = reason;
    this.openedAt = openedAt;
    this.status = DisputeStatus.OPEN;
  }

  /**
   * Factory method: the only way to open a new dispute. Checks every input before an object exists,
   * so a half-built Dispute can never escape. Every new dispute starts as OPEN.
   *
   * @param transactionId the disputed transaction; must not be null
   * @param reason the customer's reason; must not be null
   * @param openedAt when the dispute was opened; passed in so tests can use a fixed time
   * @return a new, unsaved dispute
   */
  public static Dispute open(Long transactionId, String reason, Instant openedAt) {
    Objects.requireNonNull(transactionId, "transactionId");
    Objects.requireNonNull(reason, "reason");
    Objects.requireNonNull(openedAt, "openedAt");
    return new Dispute(transactionId, reason, openedAt);
  }

  /** Returns the database id, or null before the dispute is saved. */
  public Long getId() {
    return id;
  }

  /** Returns the id of the disputed card transaction. */
  public Long getTransactionId() {
    return transactionId;
  }

  /** Returns the customer's reason in their own words. */
  public String getReason() {
    return reason;
  }

  /** Returns the current status. */
  public DisputeStatus getStatus() {
    return status;
  }

  /** Returns when the dispute was opened. */
  public Instant getOpenedAt() {
    return openedAt;
  }
}
