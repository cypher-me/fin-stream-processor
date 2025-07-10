# Changelog

## v1.0.0 — 2025-07-10

### Features
- Distributed transaction clearing via 6-step Saga orchestration pattern
- Event-driven microservices over Apache Kafka with Spring Cloud Stream
- Idempotent transaction initiation using Redis key-value store
- Distributed saga locking via Redis SET NX to serialize concurrent events
- MongoDB replica set for multi-document ACID transaction support
- Automatic stuck saga recovery via scheduled polling
- API gateway routing all external traffic through single ingress
- Comprehensive E2E test suite validating full 17-event saga flow

### Services
- transaction-service (port 8081)
- account-service (port 8082)
- clearing-service (port 8083)
- reconciliation-service (port 8084)
- notification-service (port 8085)
- saga-orchestrator-service (port 8086)
- api-gateway (port 8080)

### Bug Fixes
- Prevent negative reserved balance on concurrent compensation
- Handle duplicate Kafka event delivery via step idempotency guard
- Translate MongoDB duplicate key error to 409 Conflict HTTP response
- Correct interbank ClearingMethod selection logic
