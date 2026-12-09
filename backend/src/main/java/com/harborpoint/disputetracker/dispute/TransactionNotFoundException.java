package com.harborpoint.disputetracker.dispute;

/**
 * Thrown when a dispute names a card transaction that does not exist. The web layer maps it to 404.
 * Unchecked (RuntimeException) so callers are not forced to catch it at every level.
 */
public class TransactionNotFoundException extends RuntimeException {

  /**
   * Creates the exception with a message that names the missing id.
   *
   * @param transactionId the id that was not found
   */
  public TransactionNotFoundException(Long transactionId) {
    super("Card transaction " + transactionId + " was not found");
  }
}
