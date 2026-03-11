#!/bin/bash
set -e

KAFKA_BROKER="${KAFKA_BROKER:-localhost:9092}"
KAFKA_CONTAINER="${KAFKA_CONTAINER:-fin-stream-processor-kafka-1}"

TOPICS=(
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

for TOPIC in "${TOPICS[@]}"; do
  docker exec "$KAFKA_CONTAINER" kafka-topics \
    --create \
    --bootstrap-server "$KAFKA_BROKER" \
    --topic "$TOPIC" \
    --partitions 6 \
    --replication-factor 1 \
    --if-not-exists
  echo "Created: $TOPIC"
done
