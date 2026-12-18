# AI Usage Notes (`AI_USAGE.md`)

## 1. Where I Used AI
- **Project setup and boilerplate**: Generated the initial Maven `pom.xml`, Spring Boot package layout, entity getters/setters, and OpenAPI configuration.
- **Dynamic query logic**: Drafted the JPA `Specification` predicates for combining optional search and filter parameters.
- **Tests**: Generated initial Mockito, MockMvc, `@DataJpaTest`, and `TestRestTemplate` test templates.
- **Frontend UI & docs**: Created the single-page HTML/JS dashboard in `src/main/resources/static/index.html` and initial drafts of the project documentation.

## 2. How I Used It
- I constrained the prompts to a standard layered architecture (`Controller -> Service -> Repository`), plain Java POJOs, Bean Validation (`@Valid`), and a single `ErrorResponse` contract rather than letting the tool invent custom abstractions.
- For tests, I asked specifically for edge cases (duplicate email on create vs. update, negative experience, blank names, missing IDs) alongside happy paths.

## 3. How I Validated the Output
- Compiled the codebase with JDK 21 and Maven (`mvn test`, `mvn package`).
- Verified all 24 automated tests pass across the four layers (`CandidateServiceTest`, `CandidateControllerTest`, `CandidateRepositoryTest`, and `CandidateIntegrationTest`).
- Reviewed the generated SQL queries in the `@DataJpaTest` output to confirm the `skills` join and `distinct` behavior worked as intended.

## 4. Changes I Made to AI-Generated Output
- **Fixed H2 2.x connection URL**: The initial `application.properties` combined `AUTO_SERVER=TRUE` and `DB_CLOSE_ON_EXIT=FALSE`, which failed during `CandidateIntegrationTest` with `JdbcSQLFeatureNotSupportedException`. I removed `DB_CLOSE_ON_EXIT=FALSE` from runtime properties and added an isolated `src/test/resources/application.properties` using `jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1`.
- **Deduplicated `skills` joins in `CandidateSpecification`**: The first draft joined `candidate_skills` without `query.distinct(true)`, which causes duplicate rows when a candidate has multiple matching skills. I added `query.distinct(true)` for both `search` and `skill` joins.
- **Fixed email uniqueness check on update**: Changed the update validation to `existsByEmailIgnoreCaseAndIdNot(email, id)` so updating a candidate without changing their email does not trigger a false `409 Conflict`.
- **Structured field-level validation errors**: Updated `ErrorResponse` and `GlobalExceptionHandler` to return a `validationErrors` map (`field -> message`) instead of concatenating errors into a single string.

## 5. Recommendations I Chose Not to Follow
- **Lombok**: Passed on `@Getter`/`@Setter`/`@Builder` to keep the codebase plain Java with zero annotation-processor setup or JDK 21 compatibility issues.
- **Docker + PostgreSQL for local evaluation**: Chose file-backed H2 (`./data/crmdb`) instead so anyone reviewing the assignment can run `mvn spring-boot:run` or `mvn test` immediately with no external database setup, while documenting PostgreSQL migration in `DESIGN.md`.
- **QueryDSL**: Chose standard Spring Data JPA `Specification` over QueryDSL to avoid extra APT code-generation steps during compilation.
- **Separate React/SPA build**: Kept a self-contained static `index.html` inside Spring Boot so the backend and UI run together from one command without Node.js/npm.
