# Bhargav-Microservice-one — Project Details

This file is the working reference for the DummyJSON data sync learning project. Keep it aligned with decisions made during implementation so future work can continue from the project context without repeating the requirements.

## Project Goal

Build a simple Spring Boot learning project that periodically fetches one todo and one quote from DummyJSON, converts the responses into Java objects, and stores them in PostgreSQL. Temporal owns the recurring workflow schedule. The project is for learning; keep the code readable, beginner-friendly, and consistent with standard Spring Boot practices. Avoid unnecessary abstractions and overengineering.

Implement one development phase at a time. For each phase, explain what is being built, the steps, classes and annotations introduced, how the pieces communicate, and how to run and verify it. After completing a phase, stop and wait for the user's confirmation before starting the next phase.

## Project Identity and Workspace Decisions

- Project/display name: `Bhargav-Microservice-one`.
- Use this name for Maven's display name and Spring's runtime application name when those metadata are updated.
- Preserve the current Maven `artifactId` and existing Java package names unless the user later asks to rename them.
- This work belongs in the existing Maven project and uses its existing Spring Boot application launcher.
- Keep DummyJSON implementation code grouped beneath `com.bhargavspring.demoApp.dummysync`, so the existing launcher discovers it through normal component scanning.
- Put DummyJSON-specific supporting resources under `src/main/resources/dummysync/`. The root `application.yml` imports `dummysync/dummysync.yml` so these settings stay physically separate while belonging to the same running app.
- Do not generate the entire application at once. Follow the phases below and wait for confirmation at each phase boundary.

## Technology and Constraints

- Java 21
- Spring Boot 3.5.x
- Maven
- PostgreSQL and Spring Data JPA
- Temporal Java SDK and Temporal CLI for local development
- Swagger / OpenAPI
- Spring `RestClient`
- Lombok
- Current compatible dependencies: Spring Boot 3.5.16, Springdoc OpenAPI 2.10.1, and Temporal Java SDK 1.41.1.
- Use `application.yml` for Spring configuration (migrate from the current properties configuration as appropriate during the relevant phase).
- Do not use Docker, AEM, Kafka, Kubernetes, or a frontend framework.
- Use constructor-based dependency injection, basic exception handling, and simple logging.
- Do not hardcode database passwords.

## External APIs and Sync Behavior

External API base: `https://dummyjson.com`.

- Fetch todo with `GET /todos/{id}`.
- Fetch quote with `GET /quotes/{id}`.
- For each new workflow execution, allocate the next numeric ID beginning at 1. Use that same ID for both API requests and as the primary key in both stored records.
- Expected sequence: execution 1 requests `/todos/1` and `/quotes/1`; execution 2 requests `/todos/2` and `/quotes/2`; continue incrementing by one.
- Reuse the allocated ID during activity retries for the same workflow execution. A retry must not allocate another ID.
- External GET endpoints exposed by this application only fetch and return remote data; they must not allocate an ID or save records.
- If the external dataset has no record for an ID, handle the missing record without endless retries. Document how to pause the Temporal schedule when the dataset is exhausted.

## Database Design

Database name: `dummyjson_db`.

Use PostgreSQL and Spring Data JPA. Create three tables:

### `todos`

- `id` — primary key, matching the ID requested from DummyJSON
- `todo`
- `completed`
- `user_id`

### `quotes`

- `id` — primary key, matching the ID requested from DummyJSON
- `quote`
- `author`

### `sync_counter`

- `id` — primary key
- `next_id` — next ID available for a new workflow execution
- `last_run_id` — workflow identity associated with the most recent allocation, used to make allocation retries idempotent

Persist the counter so Spring Boot restarts do not reset the sequence. Use the same workflow identity to recognize a repeated allocation activity and return its already allocated ID. Assume only one workflow executes at a time for this learning project. Avoid duplicate todo and quote records on retries.

## REST API

Document endpoints with Swagger / OpenAPI. Swagger UI should be available at `http://localhost:8080/swagger-ui/index.html`.

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/external/todos/{id}` | Fetch a todo from DummyJSON without saving it or allocating an ID |
| GET | `/api/external/quotes/{id}` | Fetch a quote from DummyJSON without saving it or allocating an ID |
| GET | `/api/todos` | Retrieve stored todos |
| GET | `/api/quotes` | Retrieve stored quotes |
| POST | `/api/sync/start` | Manually start a Temporal workflow |

## Temporal Behavior

- Run Temporal locally using the Temporal CLI; do not use Docker.
- Configure a Temporal client, worker, and task queue.
- Define a workflow and activities. Keep HTTP and database work in activities, not in workflow implementation code.
- Workflow flow: allocate ID, fetch todo and quote, then save both records.
- Add a Temporal Schedule that starts the workflow every 15 minutes. Do not use Spring Boot `@Scheduled`.
- Configure the schedule with the `SKIP` overlap policy.
- Set basic activity timeouts and retries. Allocation retries must reuse the workflow's ID.
- Provide the manual REST trigger and verify executions in Temporal Web UI and persisted data in PostgreSQL.
- Document how to pause the schedule when external records are exhausted.

## Development Phases

### Phase 1 — Environment Setup

- Verify Java 21 and Maven.
- Install PostgreSQL and pgAdmin locally, then create `dummyjson_db`.
- Install Temporal CLI on Windows.
- No Docker.

### Phase 2 — Spring Boot Initialization and Swagger

- Align the Maven project with the requested Spring Boot 3.5.x version and configure the project name.
- Configure `application.yml` and add Spring Web and Swagger dependencies as needed.
- Create a simple REST controller, start the application, and verify it through Swagger.

### Phase 3 — External API Integration

- Create `TodoDto` and `QuoteDto`.
- Configure `RestClient` using `@Configuration` and `@Bean`.
- Create `DummyJsonClient` with methods that fetch todo and quote records by ID.
- Expose the external GET endpoints and test them through Swagger.

### Phase 4 — PostgreSQL Integration

- Add Spring Data JPA and PostgreSQL dependencies and configure connectivity.
- Create entities, repositories, and service classes.
- Implement persistence and retrieval APIs.
- Implement the persistent, retry-safe incremental ID mechanism.
- Verify records in pgAdmin.

### Phase 5 — Temporal Integration

- Add the Temporal Java SDK and configure client, worker, and task queue.
- Create workflow and activity interfaces and implementations.
- Implement allocation, fetch, and save through activities.
- Add the REST endpoint that starts a workflow manually.
- Verify execution in Temporal Web UI and saved records in PostgreSQL.

### Phase 6 — Temporal Scheduling

- Create a Temporal Schedule running every 15 minutes with `SKIP` overlap policy.
- Configure basic activity timeouts and retries, ensuring allocation retries reuse the same ID.
- Handle missing external records without endless retries.
- Verify automatic ID increments and database inserts; document schedule pausing.

### Phase 7 — Final Verification and Documentation

- Verify the complete flow, restart behavior, duplicate prevention, and basic API failure/retry behavior.
- Add simple logging and exception handling.
- Create or update the README with startup instructions.

## Coding and Annotation Guidance

Keep the architecture simple and layered: `config`, `controller`, `client`, `dto`, `entity`, `repository`, `service`, `workflow`, and `activity`. Create only the classes needed; do not add unnecessary interfaces, utility classes, or abstraction layers.

Use these annotations where they serve the implementation; do not force them into code just to demonstrate them:

- Spring web/component/configuration: `@RestController`, `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@Service`, `@Component`, `@Configuration`, `@Bean`, `@ConditionalOnProperty`
- Persistence/transactions: `@Entity`, `@Table`, `@Id`, `@Transactional`
- Lombok: `@Data`, `@Builder` where appropriate
- OpenAPI: `@Tag`, `@Operation`
- Temporal: `@WorkflowInterface`, `@WorkflowMethod`, `@ActivityInterface`

## Environment Findings

Initial read-only workspace check found Java 21 and Maven available. PostgreSQL, pgAdmin, and the Temporal CLI were not found at that time. Temporal CLI 1.10.1 has since been installed for Windows x64 through WinGet. Its local development server was started and verified at `localhost:7233`; the Web UI returned HTTP 200 at `http://localhost:8233`. PostgreSQL and pgAdmin still need to be installed/configured before the application can run end to end.

The existing workspace is already a Spring Boot Maven application. Initially, its `pom.xml` used Spring Boot 4.1.3 and `src/main/resources/application.properties` configured an in-memory H2 database. The implementation now uses Spring Boot 3.5.16 and PostgreSQL at runtime; H2 remains test-scoped only. Existing product-learning code and Java packages are retained.

## Implemented Project Files

- DummyJSON code is under `src/main/java/com/bhargavspring/demoApp/dummysync/` and is discovered by the existing launcher.
- Production database and shared application configuration are in `src/main/resources/application.yml`; DummyJSON and Temporal options are in the imported `src/main/resources/dummysync/dummysync.yml`.
- `README.md` has local startup instructions. `src/main/Bhargav-Personal-Folder/Spring-Imp-locations.txt` lists the feature paths, and `src/main/Bhargav-Personal-Folder/Temporal-Imp-locations.txt` contains the Temporal-specific walkthrough.
- Tests cover Spring context startup with test-only H2 and the persistent counter's allocation/retry behavior.
