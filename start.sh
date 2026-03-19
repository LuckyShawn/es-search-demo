#!/usr/bin/env bash
set -e

echo "============================================"
echo "  ES Search Demo - Quick Start"
echo "============================================"
echo ""
echo "Prerequisites:"
echo "  - Java 17+"
echo "  - Docker + Docker Compose"
echo "  - Maven 3.8+"
echo ""

# Step 1: Start Elasticsearch + Kibana
echo "[Step 1] Starting Elasticsearch and Kibana..."
cd docker
docker compose up -d --build
cd ..

echo "Waiting for Elasticsearch to be ready..."
until curl -s http://localhost:9200/_cluster/health > /dev/null 2>&1; do
  sleep 5
  echo "  Still waiting..."
done
echo "Elasticsearch is ready!"
echo ""

# Step 2: Build and run
echo "[Step 2] Building the application..."
mvn clean package -DskipTests
echo ""

echo "[Step 3] Starting the application..."
mvn spring-boot:run
