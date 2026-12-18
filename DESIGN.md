# Technical & Design Document (`crmDemo`)

## 1. Architecture

The application uses a standard layered Spring Boot structure:

```
HTTP Client / Browser UI
         |
         v
CandidateController        (REST endpoints, @Valid input checks, OpenAPI docs)
         |
         v
CandidateServiceImpl       (Business rules, @Transactional boundaries, DTO mapping)
         |
         v
CandidateRepository        (Spring Data JPA + CandidateSpecification)
         |
         v
H2 Database                (File-backed at ./data/crmdb)
```

- **Controller (`controller/CandidateController`)**: Exposes CRUD and search endpoints under `/api/candidates` with explicit HTTP status codes (`200`, `201`, `204`, `400`, `404`, `409`).
- **Service (`service/CandidateServiceImpl`)**: Enforces email uniqueness on create and update, trims and normalizes fields, sets default status (`APPLIED`), and maps entities to DTOs so JPA models are not exposed directly in API responses.
- **Repository (`repository/CandidateRepository`, `CandidateSpecification`)**: Combines `JpaRepository` with `JpaSpecificationExecutor` for dynamic multi-criteria filtering.
- **Exception Handling (`exception/GlobalExceptionHandler`)**: Translates validation, malformed JSON, type mismatch, not-found, and duplicate-resource exceptions into a uniform `ErrorResponse` JSON structure.

---

## 2. Data Model

### `candidates` Table

| Column | Type | Constraints | Notes |
|---|---|---|---|
| `id` | `BIGINT` | PK, Auto-increment | Surrogate key |
| `first_name` | `VARCHAR(60)` | `NOT NULL` | |
| `last_name` | `VARCHAR(60)` | `NOT NULL` | |
| `email` | `VARCHAR(120)` | `NOT NULL`, `UNIQUE` | Stored lowercase; indexed (`idx_candidate_email`) |
| `phone` | `VARCHAR(30)` | Nullable | |
| `current_title` | `VARCHAR(100)` | Nullable | |
| `years_of_experience` | `INTEGER` | `NOT NULL` | Range 0–60; indexed (`idx_candidate_experience`) |
| `status` | `VARCHAR(30)` | `NOT NULL` | `APPLIED`, `SCREENING`, `INTERVIEWING`, `OFFERED`, `HIRED`, `REJECTED`; indexed (`idx_candidate_status`) |
| `location` | `VARCHAR(100)` | Nullable | Indexed (`idx_candidate_location`) |
| `expected_salary` | `DECIMAL(12,2)` | Nullable | |
| `notes` | `VARCHAR(1000)` | Nullable | |
| `created_at` | `TIMESTAMP` | `NOT NULL`, updatable=false | Set via `@PrePersist` |
| `updated_at` | `TIMESTAMP` | `NOT NULL` | Updated via `@PreUpdate` |

### `candidate_skills` Table
Skills are stored as a `Set<String>` via `@ElementCollection` (`candidate_id` FK -> `candidates.id`, `skill VARCHAR(50)`). This keeps the schema normalized without adding a separate `Skill` entity/service for this scope.

---

## 3. Search & Multi-Criteria Filtering

`CandidateSpecification.withCriteria(CandidateFilterCriteria)` builds JPA Criteria predicates dynamically based on whichever query parameters are present:

- **Keyword (`search`)**: Case-insensitive `LIKE %term%` across `firstName`, `lastName`, `email`, `currentTitle`, and `skills` (via `LEFT JOIN`).
- **Status (`status`)**: Exact enum match.
- **Experience (`minExperience`, `maxExperience`)**: `>=` and `<=` bounds.
- **Skill (`skill`)**: Case-insensitive `LIKE %skill%` on joined `skills`.
- **Location (`location`)**: Case-insensitive `LIKE %location%`.
- **Salary (`minSalary`, `maxSalary`)**: `>=` and `<=` bounds.

When `skills` is joined, `query.distinct(true)` is applied so candidates with multiple matching skills are not duplicated in paged results.

---

## 4. Validation, Error Handling, Logging & Security Basics

- **Validation**: `CandidateRequestDTO` uses `@NotBlank`, `@Size`, `@Email`, `@Pattern`, `@Min`, `@Max`, and `@DecimalMin`.
- **Error Responses**: `GlobalExceptionHandler` returns `ErrorResponse` with `timestamp`, `status`, `error`, `message`, `path`, and a `validationErrors` map for field errors. Unhandled exceptions return a generic `500` message without leaking stack traces to the caller.
- **Security Considerations**: All database queries use JPA Criteria/bound parameters (preventing SQL injection), the static UI escapes rendered HTML (`escapeHtml`), H2 console remote access is disabled (`web-allow-others=false`), and sensitive internal details are omitted from error responses. For multi-user deployment, Spring Security with JWT/OAuth2 and role-based access control would be added.
- **Logging**: SLF4J logs service operations (`INFO`/`DEBUG`), client/validation warnings (`WARN`), and unexpected failures (`ERROR`).

---

## 5. Evolving the Architecture for High Scale

If user concurrency and candidate volume grow substantially (e.g., millions of candidate records and high search throughput across multiple recruiter teams/tenants), I would evolve the system incrementally:

1. **Database Migration & Scaling (PostgreSQL)**
   - Replace file-backed H2 with managed PostgreSQL.
   - Route writes to a primary instance and read/search traffic to read replicas.
   - Add a `tenant_id` column and partition `candidates` by tenant (or shard with Citus if single-cluster storage/write throughput saturates).
   - Move `skills` to a `text[]` or `jsonb` column with a **GIN index** and add **`pg_trgm`** trigram indexes for substring matching before introducing a separate search engine.

2. **Dedicated Search Engine (OpenSearch / Elasticsearch)**
   - Wildcard `LIKE %...%` queries across multiple columns and joined tables degrade at millions of rows.
   - Offload keyword search, multi-criteria filtering, typo tolerance, and faceted counts (counts per status/location) to OpenSearch.
   - Sync changes asynchronously from PostgreSQL via Change Data Capture (Debezium -> Kafka -> index worker) instead of dual-writing in the request path.

3. **Caching (Redis)**
   - Cache hot `GET /api/candidates/{id}` lookups and reference metadata in Redis with `@CacheEvict` on updates and deletes.
   - Store rate-limiter counters and session/token revocation state in Redis.

4. **Asynchronous Event Processing (Kafka / RabbitMQ)**
   - Publish domain events (`CandidateCreated`, `CandidateStatusChanged`) for non-blocking tasks: email notifications, resume parsing/indexing, webhook delivery, and compliance audit logs.

5. **Stateless App Tier, Gateway & Observability**
   - Run multiple stateless Spring Boot instances behind a load balancer / API Gateway (handling TLS, OAuth2/JWT auth, tenant context, and rate limiting), using PgBouncer/RDS Proxy for connection pooling.
   - Export Micrometer metrics to Prometheus/Grafana, structured JSON logs with trace IDs, and OpenTelemetry traces to locate query bottlenecks.
