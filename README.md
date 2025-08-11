# Payment Expiration Demo (RabbitMQ TTL + DLX)

This project demonstrates how to implement delayed message processing and payment expiration using **RabbitMQ TTL (Time-To-Live)** and **Dead Letter Exchange (DLX)**.

## **Overview**

This demonstrates a simple payment system with the following workflow:

1. **API Service** creates a payment in `PENDING` state.
2. A message with the payment ID is sent to a **delay queue** with a TTL (default: 15 minutes).
3. If the payment is not confirmed before the TTL expires, RabbitMQ moves the message to a **dead-letter queue**.
4. The **Expiration Worker** consumes messages from the dead-letter queue and marks the payment as `CANCELLED`.

If the payment is confirmed before TTL, it remains `CONFIRMED` and is not cancelled.

## **How It Works**
```
[api-service] --(create payment)--> [RabbitMQ delay queue]
[RabbitMQ delay queue] --(TTL expired)--> [RabbitMQ DLX (dead letter exchange)]
[expiration-worker] <--(message from DLQ)-- [RabbitMQ DLQ]
```
- **Delay Queue** — holds messages for a specific time (TTL) before moving them to the DLX. 
- **Dead Letter Exchange (DLX)** — receives expired messages and routes them to the Dead Letter Queue.
- **Worker** — consumes from DLQ and cancels payments.

## **Queues**
- `payment.confirm.delay.queue`: Holds messages until TTL expires.
- `payment.expired.queue`: Receives expired messages.

## **Running locally**
1. Start RabbitMQ and services:
```bash
./run.sh
```
2. Create a payment
```bash
curl -X POST http://localhost:8080/payments
```
Expected response:
```bash
{"id": "67709fbc-e5bd-41e3-8a10-388b89e7ba39", "status": "PENDING"}
```
3. Wait for TTL to expire. 
The worker logs will show:
```
[DLQ] Payment 67709fbc-e5bd-41e3-8a10-388b89e7ba39 -> CANCELLED
```

## **Tech Stack**
- Java 21
- Spring Boot 3
- RabbitMQ (TTL, DLX, DLQ)
- Docker Compose
- Maven

## **Why This Approach?**
- No cron jobs – delays are handled entirely by RabbitMQ.
- Scalable – multiple workers can process expired payments in parallel.
- Reliable – no manual tracking of expiration, RabbitMQ guarantees delivery.

## License
MIT License
