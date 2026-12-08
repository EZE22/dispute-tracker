# Plan: Dispute Tracker

Every step is one branch and one pull request. Tests come first. A step is done when its done check passes and CI is green.

## Phase 0: Foundation
1. MY-101 Repository, intent and plan.
   - Done: intent.md and plan.md merged, main protected by a ruleset.
2. MY-102 Backend skeleton: Spring Boot 4.2, Java 21, Maven Wrapper, Spring Web, Actuator.
   - Tests: context loads; web layer test (MockMvc) proves GET /actuator/health returns UP.
   - Done: .\mvnw verify passes with no Mockito agent warnings.
3. MY-103 CI with GitHub Actions: build and test on every pull request; ruleset requires the check.
   - Done: a pull request shows a green check, and a failing test blocks merge.
4. Code quality in CI: Spotless format check, Checkstyle, SpotBugs, JaCoCo coverage floor, OWASP dependency check.
   - Done: each tool fails the build on a deliberate violation.

## Phase 1: Data and API
5. PostgreSQL with Docker Compose, Flyway migrations, Testcontainers for tests.
   - Tests: migration runs on a fresh database.
6. Transaction entity, repository and seed data.
   - Tests: repository test reads seeded transactions.
7. Dispute create and read API.
   - Tests: service unit tests; MockMvc tests for 201, 400 on bad input, 404 on unknown transaction.
   - Done: create and read work in Postman; collection saved in repo.
8. Status rules as a state machine in the domain.
   - Tests: every allowed and forbidden transition.
   - Done: a forbidden transition returns 409 with a clear message.
9. Notes and audit history with placeholder user.
   - Tests: each change writes one audit row with who, what, when.
10. Due dates and the team lead aging view.
    - Tests: due date calculation, including edge dates; overdue flag; sort order.

## Phase 2: Frontend
11. React app (Vite, TypeScript) with a list and detail view.
    - Tests: component tests with Vitest and Testing Library.
12. Create dispute, change status, add notes from the UI.
    - Done: full flow works by hand against the local backend.
13. Team lead view with overdue flags.

## Phase 3: Events
14. Kafka in Docker Compose; publish an event on each status change.
    - Tests: Testcontainers Kafka test asserts the event is published.
15. Separate consumer records events; handles duplicates safely.
    - Tests: consuming the same event twice records it once.

## Phase 4: AI intake workflow
16. Ollama in Docker Compose; one model interface with Spring AI.
    - Tests: interface tested with a fake model.
17. Prompt chain: extract facts, categorize, summarize, with validation between steps.
    - Tests: each step's validation; invalid output triggers retry then fallback.
18. Timeout and fallback.
    - Done: with Ollama stopped, intake returns the fallback and the app keeps working.

## Phase 5: Investigation agent
19. Read only tools: transaction lookup, customer history, merchant dispute history, similar disputes.
    - Tests: each tool unit tested; no tool can write.
20. Bounded agent loop: step limit, tool allowlist, logged trace.
    - Tests: loop stops at the step limit; an unknown tool is refused.
21. Recommendation shown in the UI; support agent accepts or rejects.
22. Evaluation set of disputes with known outcomes and a script that scores the agent.
    - Done: score recorded in a decision note.

## Phase 6: Ship
23. Full Docker Compose with health checks for every service.
    - Done: one command starts everything from a clean machine.
24. README, CHANGELOG and decision notes.
    - Done: a stranger sets up, runs and tests it in under 15 minutes.