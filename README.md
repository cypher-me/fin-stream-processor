# Distributed Financial Clearing System

An event-driven, high-throughput financial transaction clearing system built with Java 21, Apache Kafka, Spring Cloud Stream, MongoDB, and Redis. The system processes financial transactions via a distributed saga pattern, orchestrating multi-step workflows across independent microservices with full compensation support.

## Table of Contents

- [Architecture](#architecture)
- [Technology Stack](#technology-stack)
- [Modules](#modules)
- [Transaction Saga Flow](#transaction-saga-flow)
- [Kafka Topics](#kafka-topics)
- [Prerequisites](#prerequisites)
- [Local Setup](#local-setup)
- [API Reference](#api-reference)
- [Service Ports](#service-ports)
- [Environment Variables](#environment-variables)
- [Project Structure](#project-structure)
- [Observability](#observability)
- [Development](#development)

---

## Architecture

```
Client
  |
  v
api-gateway (8080)           — Spring Cloud Gateway; routes all external HTTP traffic
  |
  +-- transaction-service (8081)  ──[TransactionInitiatedEvent]──► saga-orchestrator-service (8086)
  |                               ◄──[ValidateTransactionCommand]──
  |
  +-- account-service     (8082)  ◄──[ReserveAccountFundsCommand]──
  |                               ──[AccountFundsReservedEvent]────►
  |                               ◄──[ReleaseAccountReservationCommand]──
  |
  +-- clearing-service    (8083)  ◄──[PerformClearingCommand]──────
  |                               ──[ClearingCompletedEvent]───────►
  |                               ◄──[RevertClearingCommand]────────
  |
  +-- reconciliation-svc  (8084)  ◄──[RecordReconciliationCommand]─
  |                               ──[ReconciliationRecordedEvent]──►
  |
  +-- notification-svc    (8085)  ◄──[SendNotificationCommand]─────
                                  ──[NotificationSentEvent]────────►
```

All inter-service communication happens exclusively over Kafka — no direct HTTP calls between services. The `api-gateway` is the only entry point for external clients.

### Design Principles

- **Hexagonal (Ports & Adapters) architecture** — each service has a pure domain model with inbound/outbound ports; infrastructure adapters (MongoDB, Kafka, Redis) are injected at the edges.
- **Saga Orchestration** — `saga-orchestrator-service` drives the transaction lifecycle and handles compensation on failure.
- **Idempotency** — `transaction-service` uses Redis to deduplicate requests by `requestId`.
- **Distributed locking** — `saga-orchestrator-service` uses Redis to prevent concurrent saga state mutations.
- **Event sourcing via Kafka** — all state transitions are driven by immutable domain events.

---

## Technology Stack

| Component        | Technology                          | Version    |
|------------------|-------------------------------------|------------|
| Language         | Java                                | 21         |
| Framework        | Spring Boot                         | 3.3.2      |
| Service mesh     | Spring Cloud                        | 2023.0.3   |
| Messaging        | Apache Kafka + Spring Cloud Stream  | CP 7.6.0   |
| Persistence      | MongoDB (replica set)               | 7.0        |
| Caching / locks  | Redis                               | 7.2        |
| API Gateway      | Spring Cloud Gateway                | 4.1.x      |
| Build            | Maven                               | 3.9+       |
| Containers       | Docker + Docker Compose             |            |
| Testing          | JUnit 5 + Testcontainers            | 1.20.1     |

---

## Modules

| Module                    | Description                                                                                    |
|---------------------------|------------------------------------------------------------------------------------------------|
| `common-lib`              | Shared domain events, commands, exceptions, Kafka topic constants, and utilities               |
| `transaction-service`     | Accepts transaction requests; validates them; publishes `TransactionInitiatedEvent`            |
| `account-service`         | Manages account balances; reserves/releases funds on command                                   |
| `clearing-service`        | Performs financial clearing; supports revert on saga compensation                              |
| `reconciliation-service`  | Records reconciliation entries after successful clearing                                       |
| `notification-service`    | Sends notifications (e.g., transaction completed) after reconciliation                         |
| `saga-orchestrator-service` | Orchestrates the full transaction saga; manages state in MongoDB; uses Redis for locking    |
| `api-gateway`             | Spring Cloud Gateway routing all client traffic to the correct downstream service              |
| `e2e-tests`               | End-to-end integration tests using Testcontainers (Kafka + MongoDB)                           |

---

## Transaction Saga Flow

The saga is triggered when `transaction-service` publishes a `TransactionInitiatedEvent`. The `saga-orchestrator-service` drives each step and handles failures with compensation.

### Happy Path

```
1. TransactionInitiatedEvent  ──► SagaOrchestrator creates SagaInstance
                                  ──► publishes ValidateTransactionCommand

2. TransactionValidatedEvent  ──► SagaOrchestrator advances to RESERVE_ACCOUNT_FUNDS
                                  ──► publishes ReserveAccountFundsCommand

3. AccountFundsReservedEvent  ──► SagaOrchestrator advances to PERFORM_CLEARING
                                  ──► publishes PerformClearingCommand

4. ClearingCompletedEvent     ──► SagaOrchestrator advances to RECORD_RECONCILIATION
                                  ──► publishes RecordReconciliationCommand

5. ReconciliationRecordedEvent ──► SagaOrchestrator advances to SEND_NOTIFICATION
                                   ──► publishes SendNotificationCommand (type: TRANSACTION_COMPLETED)

6. NotificationSentEvent      ──► SagaOrchestrator marks saga COMPLETED ✓
```

### Failure & Compensation

| Failure Event                    | Failed Step            | Compensation                                      |
|----------------------------------|------------------------|---------------------------------------------------|
| `TransactionValidationFailedEvent` | VALIDATE_TRANSACTION  | Saga marked FAILED — no funds reserved, no rollback needed |
| `AccountReservationFailedEvent`  | RESERVE_ACCOUNT_FUNDS  | Saga marked FAILED — no clearing started, no rollback needed |
| `ClearingFailedEvent`            | PERFORM_CLEARING       | Saga begins compensation → publishes `ReleaseAccountReservationCommand` |

The distributed lock (TTL: 30s) ensures only one concurrent saga step update per `sagaId`.

---

## Kafka Topics

All topics are created with **6 partitions** and **replication factor 1**. Run `bash scripts/create-kafka-topics.sh` after starting infrastructure.

### Events (published by services, consumed by saga-orchestrator)

| Topic                                         | Publisher              | Consumer               |
|-----------------------------------------------|------------------------|------------------------|
| `financial.clearing.transaction.initiated`    | transaction-service    | saga-orchestrator      |
| `financial.clearing.transaction.validated`    | transaction-service    | saga-orchestrator      |
| `financial.clearing.transaction.failed`       | transaction-service    | saga-orchestrator      |
| `financial.clearing.account.reserved`         | account-service        | saga-orchestrator      |
| `financial.clearing.account.reservation-failed` | account-service      | saga-orchestrator      |
| `financial.clearing.account.reservation-released` | account-service    | saga-orchestrator      |
| `financial.clearing.clearing.completed`       | clearing-service       | saga-orchestrator      |
| `financial.clearing.clearing.failed`          | clearing-service       | saga-orchestrator      |
| `financial.clearing.clearing.reverted`        | clearing-service       | saga-orchestrator      |
| `financial.clearing.reconciliation.completed` | reconciliation-service | saga-orchestrator      |
| `financial.clearing.notification.sent`        | notification-service   | saga-orchestrator      |

### Commands (published by saga-orchestrator, consumed by target services)

| Topic                                        | Publisher          | Consumer               |
|----------------------------------------------|--------------------|------------------------|
| `financial.clearing.transaction.validate`    | saga-orchestrator  | transaction-service    |
| `financial.clearing.account.reserve`         | saga-orchestrator  | account-service        |
| `financial.clearing.account.release-reservation` | saga-orchestrator | account-service    |
| `financial.clearing.clearing.perform`        | saga-orchestrator  | clearing-service       |
| `financial.clearing.clearing.revert`         | saga-orchestrator  | clearing-service       |
| `financial.clearing.reconciliation.record`   | saga-orchestrator  | reconciliation-service |
| `financial.clearing.notification.send`       | saga-orchestrator  | notification-service   |

---

## Prerequisites

- Docker and Docker Compose
- Java 21
- Maven 3.9+

---

## Local Setup

```bash
# 1. Build all modules (skip tests for speed)
mvn clean install -DskipTests

# 2. Start all infrastructure and application containers
docker-compose up -d

# 3. Wait for Kafka and MongoDB to be ready (~10s)
sleep 10

# 4. Create all Kafka topics
bash scripts/create-kafka-topics.sh
```

To rebuild a single service after code changes:

```bash
mvn clean package -pl account-service -DskipTests --no-transfer-progress
docker compose up -d --build --no-deps account-service
```

---

## API Reference

All requests go through the API Gateway at `http://localhost:8080`.

### Create an Account

```bash
curl -X POST http://localhost:8080/api/v1/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "ownerId": "owner-001",
    "initialBalance": 10000.00,
    "currency": "USD"
  }'
```

**Response (201 Created):**
```json
{
  "id": "acc-uuid",
  "ownerId": "owner-001",
  "balance": 10000.00,
  "currency": "USD"
}
```

### Submit a Transaction (End-to-End)

```bash
# Step 1: Create source account
SOURCE=$(curl -s -X POST http://localhost:8080/api/v1/accounts \
  -H "Content-Type: application/json" \
  -d '{"ownerId":"owner-001","initialBalance":10000.00,"currency":"USD"}')

SOURCE_ID=$(echo $SOURCE | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])")

# Step 2: Create destination account
DEST=$(curl -s -X POST http://localhost:8080/api/v1/accounts \
  -H "Content-Type: application/json" \
  -d '{"ownerId":"owner-002","initialBalance":1000.00,"currency":"USD"}')

DEST_ID=$(echo $DEST | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])")

# Step 3: Submit transaction
curl -X POST http://localhost:8080/api/v1/transactions \
  -H "Content-Type: application/json" \
  -d "{
    \"requestId\": \"req-$(date +%s)\",
    \"sourceAccountId\": \"$SOURCE_ID\",
    \"destinationAccountId\": \"$DEST_ID\",
    \"amount\": 500.00,
    \"currency\": \"USD\",
    \"transactionType\": \"CREDIT_TRANSFER\"
  }"
```

The transaction response is accepted immediately. The full clearing saga runs asynchronously over Kafka. Monitor progress via the Kafka UI at `http://localhost:8090` or by tailing service logs:

```bash
docker logs fin-stream-processor-saga-orchestrator-service-1 -f
```

---

## Service Ports

| Service                   | Port | Direct URL                   |
|---------------------------|------|------------------------------|
| api-gateway               | 8080 | http://localhost:8080        |
| transaction-service       | 8081 | http://localhost:8081        |
| account-service           | 8082 | http://localhost:8082        |
| clearing-service          | 8083 | http://localhost:8083        |
| reconciliation-service    | 8084 | http://localhost:8084        |
| notification-service      | 8085 | http://localhost:8085        |
| saga-orchestrator-service | 8086 | http://localhost:8086        |
| kafka-ui                  | 8090 | http://localhost:8090        |
| kafka (external)          | 9092 | localhost:9092               |
| mongodb                   | 27017 | localhost:27017             |
| redis                     | 6379 | localhost:6379               |
| zookeeper                 | 2181 | localhost:2181               |

---

## Environment Variables

Each application service accepts the following environment variables (Docker Compose injects these automatically):

| Variable                  | Default (local)                                | Used by                                               |
|---------------------------|------------------------------------------------|-------------------------------------------------------|
| `MONGODB_URI`             | `mongodb://localhost:27017/financial_clearing` | All services except api-gateway                       |
| `KAFKA_BROKERS`           | `localhost:9092`                               | All services except api-gateway                       |
| `REDIS_HOST`              | `localhost`                                    | transaction-service, account-service, saga-orchestrator |
| `REDIS_PORT`              | `6379`                                         | transaction-service, account-service, saga-orchestrator |
| `CLEARING_SIMULATION_DELAY_MS` | `200`                                    | clearing-service                                      |
| `TRANSACTION_SERVICE_URL` | `http://localhost:8081`                        | api-gateway                                           |
| `ACCOUNT_SERVICE_URL`     | `http://localhost:8082`                        | api-gateway                                           |
| `CLEARING_SERVICE_URL`    | `http://localhost:8083`                        | api-gateway                                           |
| `RECONCILIATION_SERVICE_URL` | `http://localhost:8084`                     | api-gateway                                           |
| `NOTIFICATION_SERVICE_URL`| `http://localhost:8085`                        | api-gateway                                           |

MongoDB is configured as a replica set (`rs0`) to enable transactions and change streams. The `mongo-init` container initialises the replica set automatically on first startup.

---

## Project Structure

```
fin-stream-processor/
├── common-lib/                  # Shared events, commands, exceptions, Kafka topic constants
│   └── src/main/java/com/financialclearing/common/
│       ├── command/             # Command POJOs (ValidateTransactionCommand, ReserveAccountFundsCommand, …)
│       ├── event/               # Event POJOs (TransactionInitiatedEvent, AccountFundsReservedEvent, …)
│       ├── exception/           # Domain exceptions (InsufficientFundsException, SagaNotFoundException, …)
│       ├── messaging/           # KafkaConsumerErrorHandler
│       ├── topic/               # KafkaTopics — all topic name constants
│       └── util/                # EventIdGenerator
├── transaction-service/         # REST API + transaction initiation + validation consumer
├── account-service/             # Account CRUD + funds reservation/release
├── clearing-service/            # Financial clearing execution + revert
├── reconciliation-service/      # Reconciliation record creation
├── notification-service/        # Notification dispatch
├── saga-orchestrator-service/   # Saga state machine + distributed lock + compensation
├── api-gateway/                 # Spring Cloud Gateway — external routing only
├── e2e-tests/                   # Testcontainers-based end-to-end tests
├── scripts/
│   └── create-kafka-topics.sh  # Creates all 19 Kafka topics
├── docker-compose.yml
└── pom.xml                      # Root multi-module POM (Spring Boot 3.3.2, Spring Cloud 2023.0.3)
```

Each application service follows hexagonal architecture:

```
src/main/java/com/financialclearing/<service>/
├── <Service>Application.java
├── domain/
│   ├── model/          # Pure domain objects (no framework annotations)
│   └── port/
│       ├── inbound/    # Use case interfaces (implemented by application services)
│       └── outbound/   # Repository/publisher interfaces (implemented by infrastructure adapters)
├── application/
│   └── service/        # Use case implementations
└── infrastructure/
    ├── persistence/    # MongoDB documents + Spring Data repositories + adapters
    └── messaging/      # Kafka event publishers + command consumers (@Bean Consumer<T>)
```

---

## Observability

- **Kafka UI:** http://localhost:8090 — browse topics, consumer groups, message offsets, and replay messages.
- **Actuator health:** `http://localhost:<port>/actuator/health` — available on `transaction-service`, `saga-orchestrator-service`, and `api-gateway`.
- **Service logs:** `docker compose logs -f <service-name>` — each service logs saga step transitions and command handling at INFO level.

### Useful commands

```bash
# View all running containers
docker compose ps

# Tail saga orchestrator logs
docker logs fin-stream-processor-saga-orchestrator-service-1 -f

# List all Kafka topics
docker exec fin-stream-processor-kafka-1 \
  kafka-topics --bootstrap-server localhost:9092 --list

# Check consumer group lag
docker exec fin-stream-processor-kafka-1 \
  kafka-consumer-groups --bootstrap-server localhost:9092 \
  --describe --group saga-orchestrator-service
```

---

## Development

### Building

```bash
# Full build with tests
mvn clean install

# Full build, skip tests
mvn clean install -DskipTests

# Build a single module
mvn clean package -pl account-service -DskipTests --no-transfer-progress

# Resume a failed build from a specific module
mvn install -DskipTests -rf :common-lib --no-transfer-progress
```

### Rebuilding Docker images after code changes

```bash
# Rebuild and restart specific services
docker compose up -d --build --no-deps \
  account-service clearing-service saga-orchestrator-service

# Restart all application services without rebuilding infrastructure
docker compose up -d --build \
  transaction-service account-service clearing-service \
  reconciliation-service notification-service saga-orchestrator-service api-gateway
```

### Running tests

```bash
# Unit tests only
mvn test -pl account-service

# All tests (requires Docker for Testcontainers)
mvn verify
```

### Common Issues

| Problem | Cause | Fix |
|---------|-------|-----|
| Service exits with `no main manifest attribute` | `spring-boot-maven-plugin` repackage not run | Use `mvn clean package`, not just `mvn package` |
| `Multiple functional beans found` warning | Spring Cloud Stream needs explicit function routing | Set `spring.cloud.function.definition` in `application.yml` |
| MongoDB connection failures at startup | Replica set not yet initialised | Wait for `mongo-init` container to complete, then restart services |
| Kafka topics do not exist | Script not run after `docker-compose up` | Run `bash scripts/create-kafka-topics.sh` |
