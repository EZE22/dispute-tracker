package com.harborpoint.disputetracker.dispute;

/** Thrown when no dispute has the requested id. The web layer maps it to 404. */
public class DisputeNotFoundException extends RuntimeException {

  /**
   * Creates the exception with a message that names the missing id.
   *
   * @param disputeId the id that was not found
   */
  public DisputeNotFoundException(Long disputeId) {
    super("Dispute " + disputeId + " was not found");
  }
}
