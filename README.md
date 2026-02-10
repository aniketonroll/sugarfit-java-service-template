# Service Starter Template

A production-ready Java Spring Boot microservice starter template designed to be the foundation for new backend services.

---

## How to Run

### Prerequisites

| Tool   | Version |
|--------|---------|
| Java   | 21+     |
| Maven  | 3.9+    |

### Run Locally (Maven)

```bash
# Build and run tests
./mvnw clean verify        # or: mvn clean verify

# Start the service
./mvnw spring-boot:run     # or: mvn spring-boot:run
```

The service starts on **http://localhost:8080**.

### Verify It Works

```bash
# Health check
curl http://localhost:8080/health

# Process data
curl -X POST http://localhost:8080/example \
  -H "Content-Type: application/json" \
  -d '{"userId": "123", "value": 42}'
```

---

## API Reference

### `GET /health`

Shallow application health probe for load balancers and uptime monitors.

**Response** `200 OK`
```json
{
  "status": "UP",
  "version": "0.1.0",
  "timestamp": "2026-02-10T12:00:00Z"
}
```

### `POST /example`

Data processing endpoint.

**Request**
```json
{
  "userId": "123",
  "value": 42
}
```

**Response** `200 OK`
```json
{
  "status": "SUCCESS",
  "requestId": "f47ac10b-58cc-4372-a567-0e02b2c3d479"
}
```

**Error** `400 Bad Request` (validation failure)
```json
{
  "timestamp": "2026-02-10T12:00:00Z",
  "status": 400,
  "error": "Validation Failed",
  "message": "Request body contains invalid fields",
  "path": "/example",
  "requestId": "abc-123",
  "fieldErrors": [
    { "field": "userId", "message": "userId must not be blank" }
  ]
}
```

### Actuator Endpoints

| Endpoint | Purpose |
|---|---|
| `/actuator/health` | Detailed health (disk, components) |
| `/actuator/info` | Application metadata |
| `/actuator/metrics` | Micrometer metrics |
| `/actuator/prometheus` | Prometheus scrape target |

---

## Design Decisions

### 1. Package Structure — Separation by Layer

```
com.starter.service
├── config/          # Spring configuration (CORS, web)
├── controller/      # REST endpoints (thin — HTTP concerns only)
├── dto/
│   ├── request/     # Inbound payloads with validation annotations
│   └── response/    # Outbound payloads (immutable records)
├── exception/       # Centralised @RestControllerAdvice error handling
├── filter/          # Servlet filters (request ID, access logging)
├── model/           # Domain enums and entities
├── service/         # Business logic (no HTTP awareness)
└── util/            # Shared helpers (currently empty — kept as convention)
```

**Why layers over features?** For a starter template, layer-based packaging makes the architectural contract immediately obvious to new engineers. When the service grows, teams can refactor to feature-based packages; the clean layer boundaries make that migration safe.

### 2. Java Records for DTOs

Request and response objects are Java `record` types — immutable, concise, and free of boilerplate. This eliminates the need for Lombok and keeps the dependency tree minimal.

### 3. Request ID Propagation (X-Request-Id)

A servlet filter runs before everything else. It either generates a UUID or reuses the caller's `X-Request-Id` header, puts it in SLF4J MDC, and echoes it in the response. Every log line is automatically traceable across distributed systems.

### 4. Unified Error Envelope

A single `@RestControllerAdvice` catches validation errors, malformed JSON, 404s, and unexpected 500s, mapping them all to the same `ErrorResponse` shape. Consumers never see raw stack traces, and they can write a single error-handling path regardless of which endpoint they call.

### 5. Metrics with Micrometer + Prometheus

The service exposes a `/actuator/prometheus` scrape endpoint out of the box. A custom `data.processed.total` counter in the service layer demonstrates how to add business-level metrics alongside the auto-configured JVM / HTTP metrics.

### 6. Graceful Shutdown

Configured via `server.shutdown=graceful` with a 30-second drain period. In-flight requests complete before the JVM exits, which prevents 502s during rolling deployments.

### 7. Multi-Stage Docker Build

The Dockerfile uses a two-stage build (JDK to compile, JRE to run) to keep the final image small. The container runs as a non-root user and respects cgroup memory limits via `-XX:+UseContainerSupport`.

---

## Assumptions

- **No persistence layer**: The assignment focuses on structure and operational readiness. Adding JPA / a database would be straightforward — a `repository/` package and a Spring Data interface.
- **No authentication/authorization**: In a real environment this would be handled by a gateway or Spring Security; adding it here would add complexity without demonstrating architectural intent.
- **Java 21**: Chosen for long-term support (LTS), virtual thread readiness, and record pattern matching. If the org is on 17 the migration cost is negligible.
- **No Lombok**: Java records + constructor injection eliminate most of the boilerplate Lombok traditionally solved. Fewer annotation processors = simpler builds.

---

## Future Roadmap

If this were a long-term production service, the following would be next:

| Priority | Item | Notes |
|----------|------|-------|
| P0 | **Spring Security / JWT** | Auth layer with role-based access control |
| P0 | **CI/CD pipeline** | GitHub Actions workflow for build → test → image push → deploy |
| P0 | **Structured JSON logging** | Replace pattern logs with Logstash encoder for log aggregators |
| P1 | **Rate limiting** | Bucket4j or gateway-level throttling to protect the service |
| P1 | **Database integration** | Spring Data JPA + Flyway migrations |
| P1 | **Distributed tracing** | Micrometer Tracing with Zipkin/Jaeger export |
| P2 | **API documentation** | SpringDoc OpenAPI (Swagger UI) auto-generated from controllers |
| P2 | **Circuit breaker** | Resilience4j for downstream service calls |
| P2 | **Caching** | Spring Cache abstraction backed by Redis |
| P3 | **Contract testing** | Spring Cloud Contract or Pact for API compatibility |
| P3 | **Feature flags** | LaunchDarkly or Unleash integration for safe rollouts |

---

## Running Tests

```bash
# Unit + integration tests
mvn clean verify

# Only unit tests
mvn test