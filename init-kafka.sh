#!/bin/sh

BROKERS="kafka-1:9092,kafka-2:9092,kafka-3:9092"

echo "Waiting for Kafka brokers to be ready..."

until kafka-topics --bootstrap-server $BROKERS --list > /dev/null 2>&1; do
  echo "Kafka is still starting up... waiting 2s"
  sleep 2
done

echo "Kafka is up! Creating topics..."

MAIN_TOPIC=updates.notifications
DLQ_TOPIC=updates.notifications.dlq

kafka-topics --bootstrap-server kafka-1:9092 --create --if-not-exists \
  --topic "$MAIN_TOPIC" \
  --partitions 3 \
  --replication-factor 3 \
  --config min.insync.replicas=2 \
  --config retention.ms=604800000

kafka-topics --bootstrap-server kafka-1:9092 --create --if-not-exists \
  --topic "$DLQ_TOPIC" \
  --partitions 3 \
  --replication-factor 3 \
  --config min.insync.replicas=2 \
  --config retention.ms=-1

echo "Topics created: $MAIN_TOPIC, $DLQ_TOPIC"
