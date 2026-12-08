# System Design in Practice

A hands-on system design series where we build a production-ready e-commerce system from scratch.
Each post introduces a real scaling problem, proves it with benchmarks, then fixes it.
By the end of the series the system handles 1M+ concurrent users.

## The Series

| Post | Topic | Git Tag | Status |
|------|-------|---------|--------|
| #1 | Bare minimum — no cache, collapses at 300 users | `post-01-problem` | ✅ Published |
| #1 fix | Redis caching — 35x faster, 0% errors | `post-01-fix` | ✅ Published |
| #2 | Horizontal scaling with Nginx — 3 instances per service | `post-02` | ✅ Published |
| #3 | Database scaling — read replicas + PgBouncer | `post-03` | 🔜 Coming soon |
| #4 | Query optimization — cursor-based pagination | `post-04` | 🔜 Coming soon |
| #5 | Circuit Breaker with Resilience4j | `post-05` | 🔜 Coming soon |
| #6 | Service Discovery with Eureka | `post-06` | 🔜 Coming soon |
| #7 | Message Queues with Kafka | `post-07` | 🔜 Coming soon |
| #8 | API Gateway with Spring Cloud Gateway + JWT | `post-08` | 🔜 Coming soon |
| #9 | Reactive with Spring WebFlux | `post-09` | 🔜 Coming soon |
| #10 | Observability — tracing, metrics, alerting | `post-10` | 🔜 Coming soon |

## The Domain

A simple e-commerce system — two services, one job each:

- `product-service` — serves a catalog of 100,000 products
- `order-service` — creates and retrieves orders, calls product-service to validate products

Each post builds on the same codebase. Use git tags to checkout any post's state:

```bash
git checkout post-01-problem   # bare minimum, no cache
git checkout post-01-fix       # with Redis caching
git checkout post-02           # with Nginx + 3 instances
```

## Stack

- Java 21
- Spring Boot 3.3
- PostgreSQL 15
- Redis 7
- Nginx
- Docker Compose
- k6 (load testing)

## Running Locally

### Prerequisites
- Java 21
- Maven
- Docker + Docker Compose
- k6 (`brew install k6`)

### Start the system

```bash
git clone https://github.com/mojib2014/system-design.git
cd system-design/ecommerce

# Start infrastructure
docker compose up -d

# Terminal 1 — product-service
cd product-service && mvn spring-boot:run
# wait for: "Seeding complete."

# Terminal 2 — order-service
cd order-service && mvn spring-boot:run
# wait for: "Seeding complete."
```

### Run the load test

```bash
cd load-test
k6 run benchmark.js
```

### Run with Docker (post-02 and later)

```bash
# Build jars first
cd product-service && mvn clean package -q -DskipTests
cd ../order-service && mvn clean package -q -DskipTests

# Start full stack — 3 instances per service + Nginx
cd .. && docker compose up --build
```

## Benchmark Results So Far

| Tag | Scenario | p(95) orders | p(95) products | req/s | Errors |
|-----|----------|-------------|----------------|-------|--------|
| `post-01-problem` | No cache, single instance | 1.19s | 26ms | 270 | 0% |
| `post-01-fix` | Redis cache, single instance | 34ms | 8ms | 758 | 0% |
| `post-02` | 3 instances + Nginx | 3.31s | 21ms | 282 | 0% |

## Follow Along

Substack: https://mojibmohammad.substack.com/

Each post walks through the problem, the fix, and the benchmark results with real terminal screenshots.
