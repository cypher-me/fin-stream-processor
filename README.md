# Distributed Financial Clearing System

An event-driven, high-throughput financial transaction clearing system built with Java 21, Apache Kafka, Spring Cloud Stream, MongoDB, and Redis.

## Architecture

```
Client
  |
  v
api-gateway (8080)
  |
  +-- transaction-service (8081)  --[TransactionInitiatedEvent]--> saga-orchestrator-service (8086)
  +-- account-service     (8082)  <--[ReserveAccountFundsCommand]-- saga-orchestrator-service
  +-- clearing-service    (8083)  <--[PerformClearingCommand]------- saga-orchestrator-service
  +-- reconciliation-svc  (8084)  <--[RecordReconciliationCommand]-- saga-orchestrator-service
  +-- notification-svc    (8085)  <--[SendNotificationCommand]------ saga-orchestrator-service
```

All services communicate exclusively via Kafka. No direct HTTP service-to-service calls.

## Prerequisites

- Docker and Docker Compose
- Java 21
- Maven 3.9+

## Local Setup

```bash
mvn clean install -DskipTests
docker-compose up -d
sleep 10
bash scripts/create-kafka-topics.sh
```

## Testing a Transaction End-to-End

```bash
curl -X POST http://localhost:8080/api/v1/accounts \
  -H "Content-Type: application/json" \
  -d '{"ownerId":"owner-001","initialBalance":10000.00,"currency":"USD"}'

curl -X POST http://localhost:8080/api/v1/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "requestId":"req-001",
    "sourceAccountId":"<account-id>",
    "destinationAccountId":"<dest-account-id>",
    "amount":500.00,
    "currency":"USD",
    "transactionType":"CREDIT_TRANSFER"
  }'
```

## Service Ports

| Service                  | Port |
|--------------------------|------|
| api-gateway              | 8080 |
| transaction-service      | 8081 |
| account-service          | 8082 |
| clearing-service         | 8083 |
| reconciliation-service   | 8084 |
| notification-service     | 8085 |
| saga-orchestrator-service| 8086 |
| kafka-ui                 | 8090 |

## Observability

Kafka UI: http://localhost:8090
