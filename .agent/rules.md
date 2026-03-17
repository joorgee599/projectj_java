---
trigger: always_on
---

# 🏗️ Architecture: Hexagonal Standard

Every module (domain) must follow this exact folder structure to ensure consistency, decoupling, and a clean domain layer.

### Standard Module Structure
```text
{module}/
├── api/                             # Entry Layer (REST / API)
│   ├── controller/                  # REST Controllers
│   ├── dto/                         # Data Transfer Objects
│   │   ├── request/                 # Request DTOs
│   │   └── response/                # Response DTOs (Prefer records)
│   ├── handler/                     # Exception Handlers
│   └── mapper/                      # API Mappers (Domain <-> DTO)
├── application/                     # Application Layer (Orchestration)
│   ├── service/                     # Service Implementations
│   └── usecase/                     # Use Case Interfaces (Inbound Ports)
├── domain/                          # Domain Layer (Business Logic)
│   ├── exception/                   # Domain Exceptions
│   ├── model/                       # Domain Models (POJOs)
│   └── port/                        # Domain Ports
│       └── out/                     # Outbound Port Interfaces
└── infrastructure/                  # Infrastructure Layer (Details)
    ├── adapter/                     # Hexagonal Adapters
    │   ├── external/                # Adapters for OTHER domains (Calls UseCases)
    │   └── inbound/                 # (Optional) Other entry adapters
    └── persistence/                 # Persistence Logic (Local to module)
        ├── adapter/                 # Hexagonal Adapters (Local DB)
        │   └── inbound/             # Primary Database Adapter (Repository impl)
        ├── entity/                  # JPA Entities
        ├── mapper/                  # Persistence Mappers (Domain <-> Entity)
        └── repository/              # Spring Data Repository Interfaces
```

---

### Key Architectural Rules
1. **Dependency Direction**: Dependencies must point inwards. `infrastructure` depends on `domain`, but `domain` must never depend on `infrastructure` or any framework.
2. **Ports & Adapters**: Use `application/usecase` for entries and `domain/port/out` for exits. 
3. **Decoupling (Inter-module)**: Services must NOT import repositories or services from other modules directly. 
    - Define a local `Port` in your own `domain/port/out`.
    - Implement an `Adapter` in `infrastructure/adapter/outbound/`. (Note: use `outbound` for calls GOING OUT to other modules).
    - **RULE**: External adapters should call the **UseCase** of the target module, never its Repository.
4. **User-Centric Security**: All identity-related data (`User`, `Role`, `Permission`) and their persistence logic must reside in the `users` domain. The `auth` domain handles only the technical infrastructure (JWT, Security Config).
5. **DTO Immortality**: Always use Java `record`s for Response DTOs to ensure immutability.
6. **Standard Naming**: Package names must be singular (e.g., `service` not `service`).

---

### 🛡️ Quality & Documentation Gate
1. **70% Test Coverage**: Every change MUST maintain or reach at least 70% test coverage.
2. **Mandatory Documentation**: Every change must be documented in `CHANGELOG.md` following the standard in `DEVELOPMENT_STANDARDS.md`.
3. **Flyway Documentation**: Each migration must be explained in `src/main/resources/db/migration/README.md`.
4. **Hexagonal Integrity**: Architecture tests (ArchUnit) must pass for every change.
