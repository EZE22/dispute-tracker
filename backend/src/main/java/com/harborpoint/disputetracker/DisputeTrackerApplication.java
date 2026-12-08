package com.harborpoint.disputetracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Dispute Tracker backend, a Spring Boot service that will let Harbor Point
 * Credit Union staff record and track card transaction disputes.
 *
 * <p>{@code @SpringBootApplication} is a shortcut for three annotations: it marks this class as a
 * configuration class, turns on auto-configuration (Spring Boot sets up beans such as the web
 * server and the actuator from the dependencies in pom.xml), and turns on component scanning of
 * this package and every package below it.
 *
 * <p>A reader might get wrong: classes outside {@code com.harborpoint.disputetracker} are not
 * scanned, so new code must live in this package or a sub-package to be found.
 */
@SpringBootApplication
public class DisputeTrackerApplication {

  /**
   * Starts the application. The JVM calls this method first when the jar is run.
   *
   * <p>{@code SpringApplication.run} creates the Spring application context (all the beans), starts
   * the embedded web server, and keeps running until the process is stopped.
   *
   * @param args command line arguments, passed through to Spring so that a setting given at startup
   *     can override the configuration file
   */
  public static void main(String[] args) {
    SpringApplication.run(DisputeTrackerApplication.class, args);
  }
}
