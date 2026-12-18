# Recruit CRM - Candidate Management Application (`crmDemo`)

A Java 21 / Spring Boot REST application for managing, searching, and filtering candidate records, backed by a file-persisted H2 database.

---

## Features

- **Candidate CRUD**: Create, view, update, and delete candidate profiles.
- **Keyword Search**: Search across first name, last name, email, current title, and skills.
- **Multi-Criteria Filtering**: Combine filters for status (`APPLIED`, `SCREENING`, `INTERVIEWING`, `OFFERED`, `HIRED`, `REJECTED`), experience range (`minExperience`, `maxExperience`), skill, location, and salary range (`minSalary`, `maxSalary`), with pagination and sorting.
- **Validation & Error Handling**: Jakarta Bean Validation (`@Valid`) and centralized exception handling returning structured JSON errors (`400`, `404`, `409`, `500`).
- **Persistence**: File-backed H2 database (`./data/crmdb`) that retains records across restarts, seeded with sample candidates when empty.
- **Interactive UI & API Docs**: Built-in web UI at `/` and Swagger UI at `/swagger-ui.html`.
- **Automated Tests**: 24 unit, controller, repository, and integration tests.

---

## Tech Stack

- **Language**: Java 21
- **Framework**: Spring Boot 3.3.4 (Web, Data JPA, Validation)
- **Database**: H2 (`./data/crmdb` for runtime, in-memory `testdb` for tests)
- **API Docs**: Springdoc OpenAPI 2.6.0 (Swagger UI)
- **Testing**: JUnit 5, Mockito, AssertJ, MockMvc, `TestRestTemplate`
- **Build Tool**: Maven 3.9+

---

## Prerequisites

- JDK 21+ (`java -version`)
- Maven 3.8+ (`mvn -v`)

---

## How to Run

### Run with Maven
```bash
cd crmDemo
mvn spring-boot:run
```

### Build and Run the JAR
```bash
mvn clean package
java -jar target/crmDemo-1.0.0.jar
```

The server starts on `http://localhost:8080`.

---

## URLs

| Interface | URL | Notes |
|---|---|---|
| **Web UI** | `http://localhost:8080/` | Search, filter, create, edit, view, and delete candidates |
| **Swagger UI** | `http://localhost:8080/swagger-ui.html` | Interactive OpenAPI 3 documentation |
| **OpenAPI JSON** | `http://localhost:8080/v3/api-docs` | Raw OpenAPI spec |
| **H2 Console** | `http://localhost:8080/h2-console` | JDBC URL: `jdbc:h2:file:./data/crmdb`, User: `sa`, Password: *(empty)* |

---

## Running Tests

```bash
mvn test
```

Test coverage:
- `CandidateServiceTest` (9 tests): service logic, duplicate email checks, not-found handling.
- `CandidateControllerTest` (9 tests): MockMvc endpoint contracts, validation errors, HTTP status codes.
- `CandidateRepositoryTest` (5 tests): JPA queries and `CandidateSpecification` filters.
- `CandidateIntegrationTest` (1 test): end-to-end HTTP lifecycle (`POST` -> `GET` -> search -> `PUT` -> `DELETE` -> `404` check).

---

## REST API Reference

Base path: `http://localhost:8080/api/candidates`

### Create Candidate — `POST /api/candidates`
```bash
curl -X POST http://localhost:8080/api/candidates \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Maya",
    "lastName": "Patel",
    "email": "maya.patel@example.com",
    "phone": "+1-415-555-8291",
    "currentTitle": "Staff Software Engineer",
    "yearsOfExperience": 7,
    "status": "INTERVIEWING",
    "skills": ["Java", "Spring Boot", "Kafka", "Docker", "AWS"],
    "location": "Seattle, WA",
    "expectedSalary": 155000.00,
    "notes": "Strong system design round."
  }'
```
Returns `201 Created`.

### Get Candidate by ID — `GET /api/candidates/{id}`
```bash
curl http://localhost:8080/api/candidates/1
```
Returns `200 OK` or `404 Not Found`.

### Update Candidate — `PUT /api/candidates/{id}`
```bash
curl -X PUT http://localhost:8080/api/candidates/1 \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Aarav",
    "lastName": "Sharma",
    "email": "aarav.sharma@example.com",
    "phone": "+91-9876543210",
    "currentTitle": "Principal Backend Architect",
    "yearsOfExperience": 7,
    "status": "OFFERED",
    "skills": ["Java", "Spring Boot", "Microservices", "Kafka", "AWS"],
    "location": "Bengaluru, India",
    "expectedSalary": 140000.00,
    "notes": "Offer extended."
  }'
```
Returns `200 OK`.

### Delete Candidate — `DELETE /api/candidates/{id}`
```bash
curl -X DELETE http://localhost:8080/api/candidates/5
```
Returns `204 No Content`.

### Search & Filter — `GET /api/candidates`
Optional query parameters:
- `search` — keyword across first name, last name, email, title, and skills
- `status` — `APPLIED`, `SCREENING`, `INTERVIEWING`, `OFFERED`, `HIRED`, `REJECTED`
- `minExperience`, `maxExperience` — integer bounds
- `skill` — case-insensitive substring match against skills
- `location` — case-insensitive substring match
- `minSalary`, `maxSalary` — decimal bounds
- `page` (default `0`), `size` (default `10`), `sortBy` (default `id`), `sortDir` (`asc` or `desc`, default `asc`)

```bash
curl "http://localhost:8080/api/candidates?search=Java&minExperience=4&status=INTERVIEWING"
curl "http://localhost:8080/api/candidates?location=India&skill=Microservices&sortBy=expectedSalary&sortDir=desc"
```

### List Statuses — `GET /api/candidates/statuses`
Returns `["APPLIED","SCREENING","INTERVIEWING","OFFERED","HIRED","REJECTED"]`.

---

## Error Responses

Validation failure (`400 Bad Request`):
```json
{
  "timestamp": "2026-11-19T18:25:00.123",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for one or more fields",
  "path": "/api/candidates",
  "validationErrors": {
    "firstName": "First name is required and cannot be blank",
    "email": "Email must be a valid email address format"
  }
}
```

Duplicate email (`409 Conflict`):
```json
{
  "timestamp": "2026-11-19T18:25:00.456",
  "status": 409,
  "error": "Conflict",
  "message": "A candidate with email 'aarav.sharma@example.com' already exists",
  "path": "/api/candidates"
}
```

---

## Project Structure

```
crmDemo/
├── pom.xml
├── README.md
├── DESIGN.md
├── AI_USAGE.md
├── .gitignore
└── src/
    ├── main/
    │   ├── java/com/recruitcrm/demo/
    │   │   ├── CrmDemoApplication.java
    │   │   ├── config/OpenApiConfig.java
    │   │   ├── controller/CandidateController.java
    │   │   ├── dto/
    │   │   ├── exception/
    │   │   ├── init/DataInitializer.java
    │   │   ├── model/
    │   │   ├── repository/
    │   │   └── service/
    │   └── resources/
    │       ├── application.properties
    │       └── static/index.html
    └── test/
        ├── java/com/recruitcrm/demo/
        │   ├── CandidateIntegrationTest.java
        │   ├── controller/CandidateControllerTest.java
        │   ├── repository/CandidateRepositoryTest.java
        │   └── service/CandidateServiceTest.java
        └── resources/application.properties
```
