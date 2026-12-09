package com.harborpoint.disputetracker.dispute;

import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * HTTP endpoints for disputes. Only translates between HTTP and the service: no business rules live
 * here, and errors are left to ApiExceptionHandler.
 */
@RestController
@RequestMapping("/api/disputes")
public class DisputeController {

  private final DisputeService service;

  /**
   * Spring passes in the service.
   *
   * @param service the dispute business rules
   */
  public DisputeController(DisputeService service) {
    this.service = service;
  }

  /**
   * Opens a dispute. @Valid makes Spring check the request rules first and answer 400 if any fail.
   *
   * @param request the validated JSON body
   * @return 201 Created, a Location header for the new dispute, and the dispute as JSON
   */
  @PostMapping
  public ResponseEntity<DisputeResponse> create(@Valid @RequestBody CreateDisputeRequest request) {
    Dispute dispute = service.open(request.transactionId(), request.reason());
    // Builds the full URL from the current request, so it is right on any host or port.
    URI location =
        ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(dispute.getId())
            .toUri();
    return ResponseEntity.created(location).body(DisputeResponse.from(dispute));
  }

  /**
   * Reads one dispute.
   *
   * @param id the dispute id from the URL
   * @return the dispute as JSON; unknown ids become 404 in ApiExceptionHandler
   */
  @GetMapping("/{id}")
  public DisputeResponse get(@PathVariable Long id) {
    return DisputeResponse.from(service.get(id));
  }
}
