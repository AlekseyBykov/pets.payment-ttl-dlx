#!/usr/bin/env bash
set -e

mvn -DskipTests package

docker compose up -d --build

echo "RabbitMQ: http://localhost:15672  | API: http://localhost:8080"
