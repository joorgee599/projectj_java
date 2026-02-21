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
    - Implement an `Adapter` in `infrastructure/adapter/external/`.
    - **RULE**: External adapters should call the **UseCase** of the target module, never its Repository.
4. **DTO Immortality**: Always use Java `record`s for Response DTOs to ensure immutability.
5. **Standard Naming**: Package names must be singular (e.g., `service` not `services`).
