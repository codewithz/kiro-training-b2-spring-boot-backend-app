# Architecture Conventions — Inventory Management Service

## Package Structure

    com.example.inventory
    ├── api/              # @RestController classes only
    │   └── dto/          # Request/response DTOs
    ├── domain/           # Business logic (@Service)
    │   └── model/        # Domain entities
    ├── infrastructure/   # @Repository, external clients
    └── config/           # @Configuration classes

## Naming Conventions
- Controllers: `[Resource]Controller.java` (e.g., `InventoryController.java`)
- Services: `[Resource]Service.java` (interface) + `[Resource]ServiceImpl.java`
- Repositories: `[Resource]Repository.java` (extends `JpaRepository`)
- DTOs: `[Resource]Request.java` / `[Resource]Response.java`

## Dependency Rules
- `api/` may depend on `domain/` — never on `infrastructure/`
- `domain/` must not depend on `api/` or `infrastructure/`
- `infrastructure/` may depend on `domain/`