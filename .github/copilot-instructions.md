# Distributed Financial Clearing System - Copilot Instructions

## Project Overview

This is a high-throughput event-driven financial clearing system built for real-time transaction reconciliation across distributed microservices. The system uses the Saga pattern to ensure data consistency during high-volume periods.

## Tech Stack

- Java 21
- Apache Kafka (event streaming)
- Spring Cloud Stream (Kafka binder)
- MongoDB (persistent storage)
- Redis (caching, idempotency keys, distributed locks)
- Spring Boot 3.x
- Maven

## Strict Coding Standards

### Naming Conventions
- All class names, method names, and variable names must be fully self-describing
- No abbreviations unless universally standard (e.g., `id`, `dto`, `url`)
- Prefer verbose clarity over brevity: `transactionReconciliationService` not `txnSvc`
- Event classes end with `Event`: `TransactionInitiatedEvent`
- Command classes end with `Command`: `InitiateTransactionCommand`
- Repository interfaces end with `Repository`: `TransactionRepository`
- Service interfaces end with `Service`, implementations with `ServiceImpl`
- Saga classes end with `Saga`: `TransactionClearingSaga`
- Configuration classes end with `Configuration`: `KafkaTopicConfiguration`

### Code Style Rules
- No comments inside files of any kind (no inline, no block, no Javadoc)
- No emojis anywhere in any file
- No TODO, FIXME, HACK, or NOTE comments
- Methods must be short and single-purpose; if a method needs explaining, rename it
- Prefer composition over inheritance
- Use Java 21 features: records for DTOs/events, sealed interfaces for domain states, pattern matching
- Use `var` only when the type is obvious from the right-hand side
- All monetary values must use `BigDecimal`, never `double` or `float`
- All timestamps must use `Instant` or `ZonedDateTime`, never `Date` or `long`

### Architecture Rules
- Strict hexagonal architecture (ports and adapters)
- Each microservice is independently deployable
- No direct service-to-service HTTP calls; all communication via Kafka events
- The Saga orchestrator lives in its own service (`saga-orchestrator-service`)
- Each service owns its own MongoDB collection; no cross-service DB queries
- Redis is used for: idempotency keys, distributed locks, rate limiting cache

### Package Structure Per Service
```
com.financialclearing.{servicename}
  domain/
    model/          - Pure domain entities (no framework annotations)
    event/          - Domain events (Java records)
    command/        - Commands (Java records)
    port/
      inbound/      - Use case interfaces
      outbound/     - Repository and messaging interfaces
  application/
    service/        - Use case implementations
    saga/           - Saga step handlers
  infrastructure/
    persistence/
      entity/       - MongoDB documents
      repository/   - Spring Data Mongo repos
      adapter/      - Outbound persistence adapters
    messaging/
      publisher/    - Kafka event publishers
      consumer/     - Kafka event consumers
      adapter/      - Inbound messaging adapters
    cache/          - Redis adapters
  api/
    controller/     - REST controllers (admin/internal only)
    dto/            - Request/response DTOs (records)
```

## Microservices to Implement

1. **transaction-service** - Accepts and validates incoming transactions
2. **clearing-service** - Performs the actual clearing/settlement logic
3. **account-service** - Manages account balances and reservations
4. **reconciliation-service** - Reconciles cleared transactions against ledger
5. **saga-orchestrator-service** - Orchestrates the Saga across all services
6. **notification-service** - Emits downstream notifications on completion/failure
7. **api-gateway** - Spring Cloud Gateway entry point
8. **common-lib** - Shared domain events, constants, exceptions (not a service)

## Kafka Topic Naming Convention

All topics follow: `financial.clearing.{domain}.{event-type}`

Examples:
- `financial.clearing.transaction.initiated`
- `financial.clearing.transaction.validated`
- `financial.clearing.transaction.failed`
- `financial.clearing.account.reserved`
- `financial.clearing.account.reservation-failed`
- `financial.clearing.clearing.completed`
- `financial.clearing.clearing.failed`
- `financial.clearing.reconciliation.completed`
- `financial.clearing.saga.compensate`

## Saga Pattern Implementation

Use the Orchestration-based Saga (not choreography). The `saga-orchestrator-service` maintains saga state in MongoDB and drives each step forward or triggers compensating transactions on failure.

Saga steps for transaction clearing:
1. ValidateTransaction (transaction-service)
2. ReserveAccountFunds (account-service)
3. PerformClearing (clearing-service)
4. RecordReconciliation (reconciliation-service)
5. ReleaseAccountReservation (account-service)
6. NotifyCompletion (notification-service)

Compensating steps (reverse order on failure):
- ReleaseAccountReservation
- RevertClearing
- ReleaseAccountReservation
- NotifyFailure

## MongoDB Collection Naming

- `transactions` (transaction-service)
- `account_balances` (account-service)
- `account_reservations` (account-service)
- `clearing_records` (clearing-service)
- `reconciliation_records` (reconciliation-service)
- `saga_instances` (saga-orchestrator-service)
- `saga_step_logs` (saga-orchestrator-service)

## Redis Key Naming Convention

- Idempotency: `idempotency:{service}:{transactionId}`
- Lock: `lock:{service}:{resourceId}`
- Rate limit: `ratelimit:{clientId}:{windowStart}`
- Cache: `cache:{service}:{entity}:{id}`

TTLs:
- Idempotency keys: 24 hours
- Distributed locks: 30 seconds
- Rate limit windows: 1 minute
- Cache entries: 5 minutes

## Testing Requirements

- Unit tests for all domain model logic using JUnit 5
- Integration tests for Kafka consumers/producers using `@EmbeddedKafka`
- Integration tests for MongoDB using Testcontainers (`MongoDBContainer`)
- Integration tests for Redis using Testcontainers (`GenericContainer` with Redis image)
- End-to-end saga flow test in `saga-orchestrator-service` using all Testcontainers
- Minimum 80% line coverage enforced via JaCoCo
- Tests use AssertJ for assertions, Mockito for mocking
- No Spring context in pure unit tests
- Test class naming: `{ClassUnderTest}Test` for unit, `{ClassUnderTest}IntegrationTest` for integration

## Configuration

Each service uses:
- `application.yml` (base config)
- `application-local.yml` (local dev overrides)
- `application-test.yml` (test overrides, uses Testcontainers)

All sensitive values are externalized as environment variables with `${VAR_NAME}` syntax.

## Docker & Infrastructure

- Each service has its own `Dockerfile` using multi-stage builds with `eclipse-temurin:21-jre`
- Root `docker-compose.yml` spins up: Zookeeper, Kafka, MongoDB, Redis, all services
- Kafka UI included in docker-compose for local observability
- MongoDB replica set configured for transaction support