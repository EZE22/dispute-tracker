package com.harborpoint.disputetracker;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Gives every Spring Boot test a real, throwaway PostgreSQL database.
 *
 * <p>Import it with {@code @Import(TestcontainersConfiguration.class)}. Spring caches the test
 * context, so tests that import the same configuration share one container per run.
 *
 * <p>Public so tests in feature packages, such as transaction, can import it.
 *
 * <p>A reader might get wrong: this is not the Docker Compose database. Tests never touch local
 * data, and Docker must be running.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

  /**
   * Starts PostgreSQL in Docker and connects Spring to it.
   *
   * <p>{@code @ServiceConnection} reads the container's random port, user and password and gives
   * them to Spring's DataSource. The image matches compose.yaml so tests and local runs use the
   * same database version.
   *
   * @return the PostgreSQL container that Spring starts before tests and stops after them
   */
  @Bean
  @ServiceConnection
  PostgreSQLContainer postgresContainer() {
    return new PostgreSQLContainer(DockerImageName.parse("postgres:18.7-alpine"));
  }
}
