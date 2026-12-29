# ENLAB Application

## Overview

Spring Boot application for downloading and importing Swiss town and building address datasets into PostgreSQL.

## Tech Stack

- Spring Boot 4
- Spring Data JPA
- PostgreSQL
- Flyway
- Testcontainers

## Requirements

- Java 21+
- Maven 3.9+
- Docker and Docker Compose

## Configuration

Database configuration is handled via environment variables.

### Environment Variables

#### Windows (PowerShell)

```powershell
$env:DB_URL="jdbc:postgresql://localhost:15432/projekt"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="postgres"
```

### Linux / Mac

```bash
export DB_URL=jdbc:postgresql://localhost:15432/projekt
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
```
## Start Database

```bash
docker compose up -d
```

This starts PostgreSQL with:

Database: projekt
Username: postgres
Password: postgres
Port: 15432

## ▶️ Run Application

```bash
mvn clean spring-boot:run
```

Application runs on:

```text
http://localhost:8080
```

---

## 🗄 Database Migration (Flyway)

Migration scripts are located in:

```
src/main/resources/db/migration
```

Example:

```
V1__create_gemeinde_table.sql
```

Flyway runs automatically on application startup.

---

## 🧪 Testing

### Run all (default)

```bash
mvn test
```

✔ Runs unit tests
❌ Skips integration tests

---

### Run integration tests (Docker required)

```bash
mvn test -Dgroups=integration
```

Integration tests use **Testcontainers** and require Docker.

---

## ⚠️ CI/CD (GitLab Pipeline)

Pipeline runs:

- build
- unit tests
- application checks

### Important

- Integration tests are **excluded in CI**
- Reason: Testcontainers requires Docker, which is not available in CI runner

---

## 🛠 Project Structure

```text
src/
 ├── main/
 │    ├── java/
 │    └── resources/
 │         └── db/migration/
 └── test/
      ├── controller/
      ├── integration/
      └── service/
```

---

## API Endpoints

```md
### Town Directory

- `POST /api/ortsverzeichnis/download`
- `POST /api/ortsverzeichnis/import`
- `POST /api/ortsverzeichnis/download-and-import`

### Building Addresses

- `POST /api/gebaudeadressen/download`
- `POST /api/gebaudeadressen/import`
- `POST /api/gebaudeadressen/download-and-import`
- `GET /api/adressen/search?street={street}`

Searches for addresses by street name.

Example:

```http
GET /api/adressen/search?street=Bahn
```

## Security Scan (OWASP Dependency-Check)

This project includes OWASP Dependency-Check to analyze dependencies for known vulnerabilities (CVEs).

### Run security scan

```bash
mvn verify -Pdependency-check
```

### Report location

After execution, the HTML report can be found at:

```text
target/dependency-check-report.html
```

### Example scan result

| Metric | Value |
|---|---:|
| Dependencies scanned | 88 |
| Unique dependencies | 53 |
| Vulnerable dependencies | 9 |
| Vulnerabilities found | 41 |
| Highest severity | CRITICAL |

### Notes

- The first run may take a long time because vulnerability data is downloaded.
- An NVD API key is recommended to avoid rate limiting.
- The report may contain false positives or false negatives.
- Reported vulnerabilities should always be evaluated in the application context.
---

## Building Address Import Optimization

The building address import was optimized for handling large CSV datasets efficiently.

### Optimization Goal

```text
Optimieren Sie den Import der Gebäudeadressen.
Nächste Woche vergleichen wir die Zeiten!
```

### Implemented Optimization

The original implementation used JPA entity persistence with `saveAll(...)`.

The optimized implementation now uses:

- `JdbcTemplate.batchUpdate(...)`
- batch processing
- direct SQL inserts
- reduced Hibernate overhead

### Performance Comparison

| Implementation | Imported Rows | Duration | Rows per Second |
|---|---:|---:|---:|
| JPA `saveAll` import | 3,289,556 | 3793.17 s | 867 |
| JdbcTemplate batch import | 3,289,556 | 147.07 s | 22,367 |

### Result

The optimized implementation is approximately:

```text
25.8x faster
```

than the original JPA-based import.

### Example Log Output

```text
Building address import performance:
imported=3289556,
skipped=0,
durationMs=147069,
durationSeconds=147.07,
rowsPerSecond=22367
```
---

## Hexagonal Architecture Refactoring

The project was refactored towards a Hexagonal Architecture (Ports & Adapters) structure.

### Goals

* separate business logic from technical details
* reduce coupling between services and infrastructure
* improve maintainability and testability

### Inbound Ports

The application exposes use cases through inbound ports:

* `ImportUseCase`
* `BuildingAddressImportUseCase`
* `DownloadUseCase`
* `AddressSearchUseCase`

### Outbound Ports

External systems are accessed through outbound ports:

* `TownDirectoryPersistencePort`
* `BuildingAddressPersistencePort`
* `BuildingAddressBatchPersistencePort`
* `HttpDownloader`

### Adapters

Technical implementations are located in adapters:

* Web adapter (`ImportController`)
* Persistence adapters (JPA + JDBC)
* HTTP adapter (`RestTemplateDownloader`)
* File adapter (`CsvParserService`)

### Dependency Direction

```text
Controller
    -> Inbound Port
    -> Application Service
    -> Outbound Port
    -> Adapter
    -> Database / HTTP
```

This architecture keeps the application core independent from frameworks and infrastructure technologies.


## ❗ Notes

- Do NOT store passwords in `application.yml`
- Use environment variables instead
- Flyway ensures consistent database schema
- Integration tests are separated using JUnit tags

---

## Author

Fatih Hayyar
Hochschule Luzern – ENLAB FS26
