# Agent: Common Library, API Gateway, and Infrastructure

## Goal

Implement the `common-lib` shared library, the `api-gateway` service, the root `pom.xml`, and all infrastructure files including `docker-compose.yml` and Dockerfiles.

---

## Part 1: Common Library (`common-lib`)

This is a Maven module, not a Spring Boot application. It contains shared constants, event classes, command classes, and exceptions used across all services. All services declare a dependency on this module.

### `pom.xml`

Plain Maven JAR module. No Spring Boot parent. Dependencies:
- `com.fasterxml.jackson.core:jackson-databind`
- `com.fasterxml.jackson.datatype:jackson-datatype-jsr310`

### Package: `com.financialclearing.common.event`

All are Java records with `Instant occurredAt` field.

Copy the following event records here (canonical definitions - services import from here):
- `TransactionInitiatedEvent`
- `TransactionValidatedEvent`
- `TransactionValidationFailedEvent`
- `TransactionStatusUpdatedEvent`
- `AccountFundsReservedEvent`
- `AccountReservationFailedEvent`
- `AccountReservationReleasedEvent`
- `ClearingCompletedEvent`
- `ClearingFailedEvent`
- `ClearingRevertedEvent`
- `ReconciliationRecordedEvent`
- `ReconciliationFailedEvent`
- `NotificationSentEvent`

### Package: `com.financialclearing.common.command`

All are Java records.

Copy the following command records here:
- `InitiateTransactionCommand`
- `ValidateTransactionCommand`
- `ReserveAccountFundsCommand`
- `ReleaseAccountReservationCommand`
- `PerformClearingCommand`
- `RevertClearingCommand`
- `RecordReconciliationCommand`
- `SendNotificationCommand`

### Package: `com.financialclearing.common.topic`

`KafkaTopics.java` - Interface with public static final String constants:
```java
String TRANSACTION_INITIATED = "financial.clearing.transaction.initiated";
String TRANSACTION_VALIDATED = "financial.clearing.transaction.validated";
String TRANSACTION_VALIDATION_FAILED = "financial.clearing.transaction.failed";
String TRANSACTION_VALIDATE_COMMAND = "financial.clearing.transaction.validate";
String ACCOUNT_FUNDS_RESERVED = "financial.clearing.account.reserved";
String ACCOUNT_RESERVATION_FAILED = "financial.clearing.account.reservation-failed";
String ACCOUNT_RESERVATION_RELEASED = "financial.clearing.account.reservation-released";
String ACCOUNT_RESERVE_COMMAND = "financial.clearing.account.reserve";
String ACCOUNT_RELEASE_RESERVATION_COMMAND = "financial.clearing.account.release-reservation";
String CLEARING_COMPLETED = "financial.clearing.clearing.completed";
String CLEARING_FAILED = "financial.clearing.clearing.failed";
String CLEARING_REVERTED = "financial.clearing.clearing.reverted";
String CLEARING_PERFORM_COMMAND = "financial.clearing.clearing.perform";
String CLEARING_REVERT_COMMAND = "financial.clearing.clearing.revert";
String RECONCILIATION_COMPLETED = "financial.clearing.reconciliation.completed";
String RECONCILIATION_FAILED = "financial.clearing.reconciliation.failed";
String RECONCILIATION_RECORD_COMMAND = "financial.clearing.reconciliation.record";
String NOTIFICATION_SENT = "financial.clearing.notification.sent";
String NOTIFICATION_SEND_COMMAND = "financial.clearing.notification.send";
```

### Package: `com.financialclearing.common.exception`

`TransactionNotFoundException.java` - extends `RuntimeException`
`AccountNotFoundException.java` - extends `RuntimeException`
`InsufficientFundsException.java` - extends `RuntimeException`
`DuplicateTransactionException.java` - extends `RuntimeException`
`SagaNotFoundException.java` - extends `RuntimeException`
`SagaStateConflictException.java` - extends `RuntimeException`
`ClearingRecordNotFoundException.java` - extends `RuntimeException`
`DistributedLockAcquisitionException.java` - extends `RuntimeException`

### Package: `com.financialclearing.common.util`

`EventIdGenerator.java`:
- `static String generate()` - returns `UUID.randomUUID().toString()`

`MoneySerializer.java` and `MoneyDeserializer.java`:
- Custom Jackson serializers for `BigDecimal` monetary values preserving scale

---

## Part 2: API Gateway (`api-gateway`)

### `pom.xml`

Spring Boot 3.3.x. Dependencies:
- `spring-cloud-starter-gateway`
- `spring-boot-starter-actuator`
- `micrometer-tracing-bridge-brave`

### `application.yml`

```yaml
spring:
  application:
    name: api-gateway
  cloud:
    gateway:
      routes:
        - id: transaction-service
          uri: ${TRANSACTION_SERVICE_URL:http://localhost:8081}
          predicates:
            - Path=/api/v1/transactions/**
        - id: account-service
          uri: ${ACCOUNT_SERVICE_URL:http://localhost:8082}
          predicates:
            - Path=/api/v1/accounts/**
        - id: clearing-service
          uri: ${CLEARING_SERVICE_URL:http://localhost:8083}
          predicates:
            - Path=/api/v1/clearing/**
        - id: reconciliation-service
          uri: ${RECONCILIATION_SERVICE_URL:http://localhost:8084}
          predicates:
            - Path=/api/v1/reconciliation/**
        - id: notification-service
          uri: ${NOTIFICATION_SERVICE_URL:http://localhost:8085}
          predicates:
            - Path=/api/v1/notifications/**
server:
  port: 8080
```

### `RequestLoggingFilter.java`

`@Component` implementing `GlobalFilter`:
- Logs incoming method, path, and response status for every request
- No sensitive headers or body content logged

---

## Part 3: Root `pom.xml`

Multi-module Maven project:

```xml
<modules>
  <module>common-lib</module>
  <module>transaction-service</module>
  <module>account-service</module>
  <module>clearing-service</module>
  <module>reconciliation-service</module>
  <module>saga-orchestrator-service</module>
  <module>notification-service</module>
  <module>api-gateway</module>
</modules>
```

Managed versions in `<dependencyManagement>`:
- Spring Boot 3.3.x BOM
- Spring Cloud 2023.x BOM
- Testcontainers 1.20.x BOM
- Jackson 2.17.x

---

## Part 4: Docker Compose

Create `docker-compose.yml` at root with the following services:

### Infrastructure Services

`zookeeper`:
- Image: `confluentinc/cp-zookeeper:7.6.0`
- Port: `2181`

`kafka`:
- Image: `confluentinc/cp-kafka:7.6.0`
- Depends on: `zookeeper`
- Ports: `9092` (external), `29092` (internal)
- Environment: `KAFKA_AUTO_CREATE_TOPICS_ENABLE=false`

`kafka-ui`:
- Image: `provectuslabs/kafka-ui:latest`
- Port: `8090`
- Depends on: `kafka`

`mongodb`:
- Image: `mongo:7.0`
- Port: `27017`
- Command: `--replSet rs0 --bind_ip_all`
- Volume: `mongo-data:/data/db`

`mongo-init`:
- Image: `mongo:7.0`
- Depends on: `mongodb`
- Command to initialize replica set: `mongo --eval "rs.initiate()"`
- Restart policy: `on-failure`

`redis`:
- Image: `redis:7.2-alpine`
- Port: `6379`
- Command: `redis-server --appendonly yes`
- Volume: `redis-data:/data`

### Application Services

Each application service:
- `build: ./{service-name}`
- `depends_on: [kafka, mongodb, redis]`
- Exposes appropriate port
- Environment variables:
  - `MONGODB_URI=mongodb://mongodb:27017/financial_clearing?replicaSet=rs0`
  - `REDIS_HOST=redis`
  - `REDIS_PORT=6379`
  - `KAFKA_BROKERS=kafka:29092`

Services: `api-gateway` (8080), `transaction-service` (8081), `account-service` (8082), `clearing-service` (8083), `reconciliation-service` (8084), `saga-orchestrator-service` (8086), `notification-service` (8085)

### Volumes

```yaml
volumes:
  mongo-data:
  redis-data:
```

---

## Part 5: Dockerfiles

Create `Dockerfile` in each service directory using multi-stage build:

```dockerfile
FROM eclipse-temurin:21-jdk AS builder
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn package -DskipTests

FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app
RUN addgroup --system clearing && adduser --system --ingroup clearing clearing
USER clearing
COPY --from=builder /build/target/*.jar app.jar
EXPOSE {service-port}
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
```

---

## Part 6: Kafka Topic Init Script

Create `scripts/create-kafka-topics.sh`:

```bash
#!/bin/bash
KAFKA_BROKER="${KAFKA_BROKER:-localhost:9092}"

topics=(
  "financial.clearing.transaction.initiated"
  "financial.clearing.transaction.validated"
  "financial.clearing.transaction.failed"
  "financial.clearing.transaction.validate"
  "financial.clearing.account.reserved"
  "financial.clearing.account.reservation-failed"
  "financial.clearing.account.reservation-released"
  "financial.clearing.account.reserve"
  "financial.clearing.account.release-reservation"
  "financial.clearing.clearing.completed"
  "financial.clearing.clearing.failed"
  "financial.clearing.clearing.reverted"
  "financial.clearing.clearing.perform"
  "financial.clearing.clearing.revert"
  "financial.clearing.reconciliation.completed"
  "financial.clearing.reconciliation.failed"
  "financial.clearing.reconciliation.record"
  "financial.clearing.notification.sent"
  "financial.clearing.notification.send"
)

for topic in "${topics[@]}"; do
  kafka-topics.sh --create \
    --bootstrap-server "$KAFKA_BROKER" \
    --topic "$topic" \
    --partitions 6 \
    --replication-factor 1 \
    --if-not-exists
done
```

---

## Part 7: README

Create `README.md` with:

1. Project overview
2. Architecture diagram (ASCII) showing all services and their Kafka topic connections
3. Prerequisites: Docker, Docker Compose, Java 21, Maven 3.9+
4. Local setup steps:
   - `mvn clean install -DskipTests`
   - `docker-compose up -d`
   - Wait for MongoDB replica set init
   - Run `scripts/create-kafka-topics.sh`
5. Testing a transaction end-to-end: curl commands for creating an account, then initiating a transaction
6. Kafka UI URL: `http://localhost:8090`
7. Service port reference table

---

## Acceptance Criteria

- `mvn clean install` from root builds all modules successfully
- `docker-compose up` starts all infrastructure and application services without errors
- MongoDB replica set initializes correctly for multi-document transactions
- All Kafka topics are created with 6 partitions
- API gateway correctly proxies requests to downstream services
- README provides a working local setup guide