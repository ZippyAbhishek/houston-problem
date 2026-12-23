# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Quickstart

**Build & compile:**
```bash
mvn clean install -Dmaven.test.skip=true -f api-catalog/
```

**Full build & test:**
```bash
mvn clean install -f api-catalog/
```

**Run the API locally with Docker:**
```bash
make start
```

**Note:** The Dockerfile now includes `--add-opens java.base/java.lang=ALL-UNNAMED` JVM argument to fix Orika Mapper compatibility with Java 9+ module system. If running directly with `java -jar`, add this flag:
```bash
java --add-opens java.base/java.lang=ALL-UNNAMED -jar application/api-catalog.jar --spring.config.location=classpath:/application-docker.yml
```

**Stop Docker containers:**
```bash
make stop
```

**Start only infrastructure:**
```bash
make start-infra
```

**Stop infrastructure:**
```bash
make stop-infra
```

**Run end-to-end (Karate) tests:**
```bash
make run-e2e
```

**Run performance/Gatling tests:**
```bash
make run-performance
```

**Run a single unit test:**
```bash
mvn test -f api-catalog/<test-class>
```

## Architecture

This is a Java Spring Boot REST API project (`api-catalog/`) that provides city/flight catalog services.

- **API layer**: REST controllers for City operations (GET, POST, PUT, DELETE)
- **Service layer**: Business logic with duplicate detection
- **Repository layer**: Spring Data JPA interfaces
- **Models/DTOs**: JPA entities and data transfer objects for city, country, and continent
- **Configuration**: Spring Web, Swagger documentation, MapStruct mapping, InfoEndpoint
- **Database**: MySQL with Flyway migrations

**Key tech stack:**
- Spring Boot 2.4.2 with Jetty server (port 6070)
- Spring Data JPA + Hibernate + MySQL
- MapStruct for mapping
- Flyway for database migrations
- Karate for end-to-end tests
- Testcontainers for integration testing

## Commands

| Goal | Command |
|------|---------|
| Compile (skip tests) | `mvn clean install -Dmaven.test.skip=true -f api-catalog/` |
| Full build & test | `mvn clean install -f api-catalog/` |
| Start API + Docker infra | `make start` |
| Stop Docker compose | `make stop` |
| Start only infrastructure | `make start-infra` |
| Stop infrastructure | `make stop-infra` |
| Run Karate e2e tests | `make run-e2e` |
| Run Gatling performance tests | `make run-performance` |

## Development

- **API documentation**: After running the app, Swagger UI is available at `http://localhost:6070/api/flights/catalog/documentation`
- **Database**: MySQL; credentials are configured in `api-catalog/src/main/resources/application.yml`
- **Migration location**: `api-catalog/src/main/resources/db/migration/`
- **Proactive config**: `application.yml` sets management endpoints, Jetty thread pool (min/max 10), and chaos monkey settings
- **Tests**: Unit tests in `api-catalog/src/test/`, e2e tests in `end-to-end-tests/src/test/java/` using Karate features (`.feature`) and Gatling simulations (`.scala`)

## Directory Overview

- `api-catalog/` — Main Spring Boot module
- `end-to-end-tests/` — Karate/JUnit/Gatling integration tests
- `docker-compose.yml` — Full stack (API + MySQL)
- `docker-compose-infrastructure.yml` — MySQL-only infrastructure
- `Makefile` — Orchestration targets (start, stop, test)
- `README.md` — Full setup and requirements guide