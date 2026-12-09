package com.harborpoint.disputetracker;

import com.harborpoint.disputetracker.dispute.DisputeNotFoundException;
import com.harborpoint.disputetracker.dispute.TransactionNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Turns errors into Problem Details (RFC 9457) JSON bodies for every controller.
 *
 * <p>Extending ResponseEntityExceptionHandler gives Spring's built-in errors (failed validation,
 * broken JSON) the same 400 Problem Details shape. The methods below add our own 404s. Stack traces
 * and internals never reach the client.
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

  /**
   * A dispute named a card transaction that does not exist.
   *
   * @param ex the exception, whose message names the missing id
   * @return a 404 Problem Details body
   */
  @ExceptionHandler(TransactionNotFoundException.class)
  public ProblemDetail handleUnknownTransaction(TransactionNotFoundException ex) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
  }

  /**
   * No dispute has the requested id.
   *
   * @param ex the exception, whose message names the missing id
   * @return a 404 Problem Details body
   */
  @ExceptionHandler(DisputeNotFoundException.class)
  public ProblemDetail handleUnknownDispute(DisputeNotFoundException ex) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
  }
}
