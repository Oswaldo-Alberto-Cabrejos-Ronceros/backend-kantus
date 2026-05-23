# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Kantus Backend is a Spring Boot 4.0 REST API for a restaurant management system. It handles orders, sales, cashbox, inventory, employees, and receipts (comprobantes). Java 17, PostgreSQL, JWT auth.

## Build & Run Commands

```bash
# Run the application
./mvnw spring-boot:run

# Build
./mvnw clean install

# Run all tests
./mvnw test

# Run a specific test class
./mvnw test -Dtest=ClassName

# Package JAR
./mvnw clean package
```

## Local Setup

Requires PostgreSQL running on `localhost:5432` with:
- Database: `kantus_bd`
- Default credentials: `postgres` / `123456`

Schema is auto-managed via `spring.jpa.hibernate.ddl-auto=update` — no migration tool. On first run, `DataInitializer` seeds a default admin user: `admin@kantus.com` / `Admin123!`.

Swagger UI is available at `/swagger-ui.html` after startup.

## Architecture

Each business domain lives in its own package under `com.kantus.kantusbackend` and follows a strict layered structure:

```
<domain>/
  controller/    # REST endpoints
  service/       # IXService interface + XServiceImpl
  repository/    # Spring Data JPA repositories
  entity/        # JPA entities (extend Auditable for created/modified tracking)
  dto/           # XRequest / XResponse DTOs
  mapper/        # MapStruct mappers (entity ↔ DTO)
  enums/         # Domain enums (where applicable)
```

Domains: `cashbox`, `category`, `categoryInventory`, `comprobante`, `employee`, `inventoryMovement`, `order`, `person`, `product`, `productInventory`, `sale`, `supplier`, `table`, `user`.

Cross-cutting: `security/` (JWT filter chain, UserDetailsService), `config/` (GlobalExceptionHandler, CORS, Swagger, AuditorAware).

## Security Model

JWT Bearer tokens. Roles: `ADMIN`, `CAJERO`, `MOZO`, `COCINERO`, `DELIVERY`.

Public endpoints: `POST /api/auth/**`, `GET /api/products/**`, `GET /api/categories/**`, `GET /api/tables/**`, `GET /api/orders/**`, Swagger paths.

Role restrictions are declared in `SecurityConfig.java` — add new endpoint protection there.

CORS allows origins `localhost:3000` and `localhost:3001`.

## Key Conventions

- Services always implement an `I<Name>Service` interface; inject the interface, not the impl.
- MapStruct mappers handle all entity ↔ DTO conversion — do not map manually in controllers or services.
- All entities that need audit fields should extend `Auditable`.
- Validation is done via Bean Validation annotations on DTOs (`@NotNull`, `@NotBlank`, etc.).
- `GlobalExceptionHandler` centralizes HTTP error responses — add new exception types there rather than handling in controllers.
- `jwt.secret` in `application.properties` is currently hardcoded and should be externalized before production.


## Refactoring Rules

- Preserve all existing functionality
- Do not break existing endpoints or API contracts
- Refactor incrementally and safely
- Prefer small improvements over massive rewrites
- Explain major architectural changes before applying them
- Avoid unnecessary abstractions
- Maintain backward compatibility whenever possible
- Keep the codebase understandable and maintainable
- Prioritize readability over clever implementations

## Architecture Goals

- Follow SOLID principles where appropriate
- Improve modularity and separation of concerns
- Reduce tight coupling
- Remove dead code and duplicated logic carefully
- Improve scalability and maintainability
- Improve performance without sacrificing readability
- Keep the project easy to navigate and modify

## Safety Rules

- Never delete large sections of code without confirmation
- Do not rename public APIs unnecessarily
- Avoid risky changes without explaining impact first
- Validate that functionality still works after refactors


## Collaboration Rules

- Always explain whether the requested change is a good architectural decision
- Suggest better alternatives when appropriate
- Warn about possible long-term maintenance or scalability issues
- Recommend best practices proactively
- Explain tradeoffs before implementing major changes
- Prefer educational explanations, not only code changes
- Challenge bad design decisions respectfully if there is a better approach