package com.harborpoint.disputetracker;

import static org.assertj.core.api.Assertions.assertThat;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationInfoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/**
 * Proves every Flyway migration runs cleanly on a brand new, empty PostgreSQL database.
 *
 * <p>What it protects: a fresh environment (a new laptop, CI, or a customer's first deploy) must
 * build the whole schema from zero. A migration that only works on an old database, or a typo in a
 * SQL file, fails here first.
 *
 * <p>A reader might get wrong: this does not test the data model itself. Repository tests in plan
 * step 6 do that. This test only proves the migration history is complete and healthy.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class MigrationTest {

  // Spring Boot creates this Flyway object and runs migrations with it at startup.
  // We reuse it here to ask what happened.
  @Autowired private Flyway flyway;

  /**
   * Protects: on an empty database at least one migration is applied, none are left pending, and
   * none failed.
   */
  @Test
  void allMigrationsApplyOnFreshDatabase() {
    // info() reads flyway_schema_history and compares it with the files on the classpath.
    MigrationInfoService info = flyway.info();

    // current() is the newest applied migration. null means nothing ran at all.
    assertThat(info.current()).as("at least one migration was applied").isNotNull();

    // pending() lists files Flyway found but did not run. It must be empty.
    assertThat(info.pending()).as("no migrations left pending").isEmpty();

    // Every applied row must be successful. A failed row means a broken SQL file.
    for (MigrationInfo applied : info.applied()) {
      assertThat(applied.getState().isFailed())
          .as("migration %s failed", applied.getVersion())
          .isFalse();
    }
  }
}
