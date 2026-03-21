# Domain Architecture Documentation (Hexagonal Standard)

This document serves as a comprehensive guide for developers working on any domain (module) within the project. It outlines the **Hexagonal Standard** architecture, naming conventions, and technical patterns that ensure a scalable and maintainable codebase.

---

## 🏗️ Architectural Overview

![Hexagonal Architecture](hexagonal_architecture.svg)

The project is built on **Hexagonal Architecture** (Ports and Adapters). The main objective is to protect the **Domain Layer** (Business Logic) from external influences like frameworks, databases, or UI details.

### 🧩 High-Level Structure (Mermaid)

```mermaid
graph TD
    subgraph "External Layers (Infrastructure)"
        API[API / Controllers]
        DB[(Database / Persistence)]
        EXT[External APIs / Modules]
    end

    subgraph "Application Core"
        UC[Use Cases / Interfaces]
        SVC[Services / Implementation]
    end

    subgraph "Domain Layer"
        MODEL[Domain Models / POJOs]
        PORTS[Ports / Interfaces]
        EXC[Exceptions]
    end

    %% Flow
    API --> UC
    UC --- SVC
    SVC --> MODEL
    SVC --> PORTS
    PORTS --> DB
    PORTS --> EXT
    SVC -.-> EXC
```

---

## 📂 Folder Structure & Responsibilities

Every module (e.g., `products`, `users`, `brands`) must follow this exact folder structure:

```text
{domain}/
├── api/                             # Entry Layer (REST / API)
│   ├── controller/                  # REST Controllers
│   ├── dto/                         # Data Transfer Objects (DTOs)
│   │   ├── request/                 # Request Records
│   │   └── response/                # Response Records (Immutables)
│   ├── handler/                     # Exception Handlers (Global Mapping)
│   └── mapper/                      # API Mappers (Domain <-> Request/Response)
├── application/                     # Application Layer (Orchestration)
│   ├── service/                     # Service Implementations
│   └── usecase/                     # Use Case Interfaces (Inbound Ports)
├── domain/                          # Domain Layer (Business Logic)
│   ├── exception/                   # Domain Exceptions & Error Messages
│   ├── model/                       # Domain Models (POJOs)
│   └── port/                        # Domain Ports (Definition of Exits)
│       └── out/                     # Outbound Port Interfaces
└── infrastructure/                  # Infrastructure Layer (Details)
    └── persistence/                 # Persistence Logic
        ├── adapter/                 # Hexagonal Adapters (Inbound/Primary)
        ├── entity/                  # JPA Entities (Database Mapping)
        ├── mapper/                  # Persistence Mappers (Domain <-> Entity)
        └── repository/              # Spring Data Repository Interfaces
```

---

## 🛠️ Components & Code Structure

### 1. Domain Layer (`domain/`)
The "Heart" of the system. It should never depend on infrastructure or frameworks (except for utilities like Lombok).

- **Models (`model/`)**: Simple POJOs representing the state.
    - *Example:* `Product.java` with attributes like `id`, `name`, `price`.
- **Ports (`port/out/`)**: Interfaces that define what the domain needs to do but not how.
    - *Example:* `ProductRepositoryPort` defines `findAll()`.
- **Exceptions (`exception/`)**: 
    - **Exception Class**: Extends `RuntimeException`, usually holds a `HttpStatus`.
    - **Exception Messages**: Enums with human-readable messages.

### 2. Application Layer (`application/`)
The logic coordinator.

- **Use Cases (`usecase/`)**: Interfaces representing an action (Inbound Ports).
    - *Example:* `ListProductsUseCase` defines the listing business action.
- **Services (`service/`)**: Implementations of Use Cases. They coordinate models and call ports.
    - **Critical Rule**: Services must NOT import repositories directly; they must call a local `Port`.

### 3. Infrastructure Layer (`infrastructure/`)
The implementation of technical details.

- **Persistence Entity (`entity/`)**: JPA classes annotated with `@Entity`.
- **Adapters (`adapter/`)**: Implement the Domain Ports using specific technologies (e.g., Spring Data JPA).
- **Mappers (`mapper/`)**: Libraries like MapStruct are used to convert `Entity <-> Domain`.

### 4. API Layer (`api/`)
The interface for the outside world.

- **Controllers (`controller/`)**: Expose REST endpoints.
- **DTOs (`dto/`)**: 
    - **Requests**: Validated objects for incoming data.
    - **Responses**: Java **Records** for immutability and performance.
- **Mappers (`mapper/`)**: Convert `Domain <-> Response/Request`.

---

## 🔄 Interaction Flow (Data Flow)

This diagram shows how data travels through the layers when a GET request is made:

```mermaid
sequenceDiagram
    participant Client
    participant Controller
    participant MapperAPI as API Mapper
    participant Service
    participant Port as Domain Port
    participant Adapter as Infrastructure Adapter
    participant DB as Database

    Client->>Controller: GET /api/v1/{domain}
    Controller->>Service: call useCase.execute()
    activate Service
    Service->>Port: call repositoryPort.findAll()
    Port->>Adapter: implementation
    Adapter->>DB: SQL Query
    DB-->>Adapter: List<Entity>
    Adapter->>Service: return List<DomainModel>
    deactivate Service
    Controller->>MapperAPI: toResponseList(domainModels)
    MapperAPI-->>Controller: List<ResponseRecord>
    Controller-->>Client: 200 OK (ApiReturn)
```

---

## 📏 Naming Conventions

1.  **Packages**: Singular names (e.g., `service`, `port`, `mapper`).
2.  **Domain Models**: Singular Noun (e.g., `User`, `Product`).
3.  **Persistence Entities**: Suffix `JpaEntity` or `Entity` (e.g., `ProductJpaEntity`).
4.  **Use Cases**: Suffix `UseCase` (e.g., `CreateUserUseCase`).
5.  **Adapters**: Suffix `Adapter` (e.g., `UserRepositoryAdapter`).
6.  **Ports**: Suffix `Port` (e.g., `BrandPort`).
7.  **DTOs**: Suffix `Request` or `Response` (e.g., `LoginResponse`).

---

## 🔗 Cross-Domain Communication (Module Interaction)

When a domain needs information from another domain, it follows the **Decoupling Pattern**. Dominio A never talks directly to Domain B's logic or DB.

```mermaid
graph LR
    subgraph Domain_A["Domain A (e.g., Products)"]
        ServiceA[Service A]
        PortA[Outbound Port A]
    end

    subgraph Domain_B["Domain B (e.g., Categories)"]
        UseCaseB[Inbound UseCase B]
        ServiceB[Service B]
    end

    subgraph Infrastructure_Adapter["Infrastructure Layer"]
        Adapter[Adapter A -> B]
    end

    %% Interaction Flow
    ServiceA --> PortA
    PortA --> Adapter
    Adapter --> UseCaseB
    UseCaseB --> ServiceB
```

> [!IMPORTANT]
> This pattern ensures that if Module B changes its internal persistence or structure, Module A remains unaffected as long as the UseCase interface is respected.

---

## 🔄 Domain Object Lifecycle (State Diagram)

Most domain objects follow a managed state lifecycle. This diagram represents the standard flow for a business entity (like a Product or a User):

```mermaid
stateDiagram-v2
    [*] --> Draft: Initial Creation (Inactive)
    Draft --> Active: Published / Verified
    Active --> Active: Update (Stock, Price, Name)
    Active --> OutOfStock: stock == 0
    OutOfStock --> Active: stock > 0
    Active --> Deleted: Logical Deletion
    OutOfStock --> Deleted: Logical Deletion
    Deleted --> [*]: Permanent Purge
```

---

## 🔐 Security Architecture (User-Centric)

The system uses a **Hybrid Security Model** combining **Role-Based Access Control (RBAC)** and **Direct Permission Assignment**.

### 1. Responsibility Split
- **`users` Domain**: Owns the Identity data. Contains `User`, `Role`, and `Permission` models/entities.
- **`auth` Domain**: Handles the Technical Infrastructure. Contains JWT logic, Spring Security filters, and the `SecurityUser` bridge.

### 2. Hybrid Model Logic
An user has a set of **Effective Permissions** which is the union of:
1.  All permissions associated with their assigned **Roles**.
2.  All permissions assigned **Directly** to the user.

### 3. Verification with Spring Security
Use `@PreAuthorize` on controllers or services:
- **By Role**: `@PreAuthorize("hasRole('ADMIN')")` (Note: `ROLE_` prefix is added automatically).
- **By Permission**: `@PreAuthorize("hasAuthority('READ_PRODUCTS')")`

---

## 🔍 Standard Technical Patterns

### 1. Immutability with Java Records
We use **Java Records** for all Response DTOs. This ensures that the data cannot be modified once it leaves the service layer, preventing side effects.
```java
public record ProductResponse(Long id, String name, BigDecimal price) {}
```

### 2. MapStruct for Clean Mappings
To avoid manual boilerplate code (getters/setters), we use **MapStruct**.
- **Interfaces**: Define the mapping contract.
- **Component Model**: Set to "spring" for dependency injection.
```java
@Mapper(componentModel = "spring")
public interface ProductApiMapper {
    ProductResponse toResponse(Product domain);
}
```

### 3. Builder Pattern (Lombok)
For complex object creation, we use `@Builder`. This is especially useful in Domain Models and Request DTOs.
```java
Product model = Product.builder()
    .name("New Laptop")
    .price(new BigDecimal("1200"))
    .build();
```

---

## 💡 Support Material for Developers

- **Cross-Domain Communication**: If module A needs module B, module A defines a `Port` in its domain, and module A's infrastructure has an adapter that calls module B's `UseCase`.
- **Record Usage**: Always prefer `record` for DTOs to ensure data integrity.
- **Dependency Flow**: Always Point **Inward**. Infrastructure -> Domain. Never Domain -> Infrastructure.
- **Error Handling**: Use the `domain/exception` package to define business-specific errors that the `api/handler` will then translate to standardized HTTP responses.
