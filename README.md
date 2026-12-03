# Bhargav-Microservice-one

A Spring Boot learning project that fetches DummyJSON todos and quotes, stores them in PostgreSQL, and orchestrates manual and scheduled runs with Temporal.

## Requirements

- Java 21 and Maven (or the included Maven wrapper)
- PostgreSQL running locally with a database named `dummyjson_db`
- Temporal CLI available on `PATH`
- Network access to `https://dummyjson.com`

No Docker is used.

## Prepare PostgreSQL

Create the database from pgAdmin or a PostgreSQL SQL prompt:

```sql
CREATE DATABASE dummyjson_db;
```

The app uses the PostgreSQL role `postgres` by default. Set its password in the environment before starting the app; the password is not stored in source control.

```powershell
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "<your local PostgreSQL password>"
```

The app creates or updates the `todos`, `quotes`, and `sync_counter` tables through JPA on startup. DummyJSON-specific settings are in `src/main/resources/dummysync/dummysync.yml`; the main application configuration imports that file.

## Start Temporal locally

If Temporal CLI is not installed on Windows, install it with WinGet:

```powershell
winget install --id Temporal.TemporalCLI --exact --source winget
```

Restart open terminals after installation so they pick up the updated `PATH`.

In a separate terminal, start the local Temporal development service:

```powershell
temporal server start-dev
```

It listens on `127.0.0.1:7233`; its Web UI is at [http://localhost:8233](http://localhost:8233). Keep this terminal running while using Temporal features.

## Run the application

From the repository root:

```powershell
.\mvnw.cmd spring-boot:run
```

Swagger UI: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

The Temporal schedule is registered on app startup and runs every 15 minutes with the `SKIP` overlap policy. To disable the Temporal worker and schedule registration while using the HTTP and PostgreSQL APIs, set:

```powershell
$env:TEMPORAL_ENABLED = "false"
```

PostgreSQL is still required for the application to start.

## API endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/external/todos/{id}` | Fetch a remote todo without saving it |
| GET | `/api/external/quotes/{id}` | Fetch a remote quote without saving it |
| GET | `/api/todos` | List todos stored in PostgreSQL |
| GET | `/api/quotes` | List quotes stored in PostgreSQL |
| POST | `/api/sync/start` | Start a Temporal workflow now |

The manual endpoint returns `202 Accepted`. If another scheduled or manual workflow is already running, it returns `409 Conflict`. Both use the same workflow ID to keep the learning project to one active sync at a time.

Example manual start in PowerShell:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/sync/start
```

## Workflow and ID behavior

Each new Temporal run allocates the next ID from the persistent `sync_counter` row, starting at 1. The same ID is used for `/todos/{id}`, `/quotes/{id}`, and the primary key in both tables. Allocation stores the Temporal run ID so a retried allocation activity returns the already assigned ID. Todo and quote writes happen in one transaction; saving the same primary key again updates the existing record.

A missing DummyJSON record is treated as a non-retryable activity failure. When the dataset is exhausted, open the Temporal Web UI, select **Schedules**, open `dummyjson-sync-every-15-minutes`, and choose **Pause**.

## Build and checks

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
```

Tests use an in-memory H2 database in test scope only; production configuration uses PostgreSQL. The Spring context test disables Temporal so it does not require a running Temporal server.

## Learning notes

- `PROJECT_DETAILS.md` contains the full project requirements and decisions.
- `src/main/Bhargav-Personal-Folder/Spring-Imp-locations.txt` lists feature implementation paths in the same style as the existing learning notes.
- `src/main/Bhargav-Personal-Folder/Temporal-Imp-locations.txt` separately documents the Temporal files and execution flow.
