package com.harborpoint.disputetracker.dispute;

/**
 * Every status a dispute can have. The allowed moves between them arrive in plan step 8.
 *
 * <p>A reader might get wrong: renaming a value here breaks existing rows, because the database
 * stores the name as text. Change it with a Flyway migration, never by editing this file alone.
 */
public enum DisputeStatus {
  OPEN,
  UNDER_REVIEW,
  RESOLVED,
  REJECTED
}
