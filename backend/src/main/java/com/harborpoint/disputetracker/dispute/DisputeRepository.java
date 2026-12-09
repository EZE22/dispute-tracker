package com.harborpoint.disputetracker.dispute;

import org.springframework.data.jpa.repository.JpaRepository;

/** Repository pattern: the one place the app saves and reads disputes. */
public interface DisputeRepository extends JpaRepository<Dispute, Long> {}
