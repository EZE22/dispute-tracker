package com.harborpoint.disputetracker.dispute;

import java.time.Instant;

/**
 * JSON shape of a dispute sent to clients. Kept separate from the Dispute entity so a database
 * change cannot silently change the API, and the API cannot expose fields by accident.
 *
 * @param id the dispute id
 * @param transactionId the disputed card transaction
 * @param reason the customer's reason
 * @param status the current status, as text such as "OPEN"
 * @param openedAt when the dispute was opened, in UTC
 */
public record DisputeResponse(
    Long id, Long transactionId, String reason, DisputeStatus status, Instant openedAt) {

  /**
   * Copies the fields a client may see from the entity.
   *
   * @param dispute a saved dispute
   * @return the response body
   */
  public static DisputeResponse from(Dispute dispute) {
    return new DisputeResponse(
        dispute.getId(),
        dispute.getTransactionId(),
        dispute.getReason(),
        dispute.getStatus(),
        dispute.getOpenedAt());
  }
}
