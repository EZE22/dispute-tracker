package com.harborpoint.disputetracker.dispute;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * JSON body for POST /api/disputes. The annotations are checked by Spring before the controller
 * method runs, so the service only ever sees input that passed these rules.
 *
 * @param transactionId the card transaction being disputed; required
 * @param reason the customer's reason in their own words; required, not just spaces, and at most
 *     1000 characters to match the dispute.reason column
 */
public record CreateDisputeRequest(
    @NotNull Long transactionId, @NotBlank @Size(max = 1000) String reason) {}
