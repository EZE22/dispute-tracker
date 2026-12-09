package com.harborpoint.disputetracker.transaction;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * One synthetic card transaction that a support agent can open a dispute against.
 *
 * <p>Maps one row of the card_transaction table (created by Flyway V1) to one Java object. Read
 * only from the app's point of view: there are getters and no setters, because transactions come
 * from the bank's records and must never be edited by the dispute tracker.
 *
 * <p>A reader might get wrong: Hibernate does not create this table. Flyway does. With
 * ddl-auto=validate, Hibernate only checks at startup that these fields match the columns.
 */
@Entity
@Table(name = "card_transaction")
public class CardTransaction {

  // IDENTITY: the database assigns the id (GENERATED ALWAYS AS IDENTITY in V1).
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // CHAR(4) in the table. @JdbcTypeCode tells Hibernate it is a fixed CHAR,
  // not the default VARCHAR, so the validate check matches the real column.
  @JdbcTypeCode(SqlTypes.CHAR)
  @Column(name = "card_last_four", length = 4, nullable = false)
  private String cardLastFour;

  @Column(name = "merchant_name", length = 200, nullable = false)
  private String merchantName;

  // BigDecimal is exact, matching NUMERIC(12, 2). Never double for money.
  @Column(name = "amount", precision = 12, scale = 2, nullable = false)
  private BigDecimal amount;

  @JdbcTypeCode(SqlTypes.CHAR)
  @Column(name = "currency", length = 3, nullable = false)
  private String currency;

  // Instant is an exact moment in UTC, matching TIMESTAMPTZ.
  @Column(name = "transacted_at", nullable = false)
  private Instant transactedAt;

  // Set by the database default now(). Hibernate never writes it.
  @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
  private Instant createdAt;

  /** Required by JPA to build objects from rows. Not for application code. */
  protected CardTransaction() {}

  /** Returns the database id. */
  public Long getId() {
    return id;
  }

  /** Returns the last four digits of the card. Never the full number. */
  public String getCardLastFour() {
    return cardLastFour;
  }

  /** Returns the merchant name as shown on the statement. */
  public String getMerchantName() {
    return merchantName;
  }

  /** Returns the exact amount, always positive. */
  public BigDecimal getAmount() {
    return amount;
  }

  /** Returns the ISO 4217 currency code, such as USD. */
  public String getCurrency() {
    return currency;
  }

  /** Returns when the card was used, as an exact moment. */
  public Instant getTransactedAt() {
    return transactedAt;
  }

  /** Returns when the row was created in our database. */
  public Instant getCreatedAt() {
    return createdAt;
  }
}
