---
trigger: always_on
---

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
    └── persistence/                 # Persistence Logic
        ├── adapter/                 # Hexagonal Adapters
        │   ├── inbound/             # Primary Database Adapter (Repository impl)
        │   └── outbound/            # External Adapters (Calls to other modules/APIs)
        ├── entity/                  # JPA Entities
        ├── mapper/                  # Persistence Mappers (Domain <-> Entity)
        └── repository/              # Spring Data Repository Interfaces
```

---

### Key Architectural Rules
1. **Dependency Direction**: Dependencies must point inwards. `infrastructure` depends on `domain`, but `domain` must never depend on `infrastructure` or any framework.
2. **Ports & Adapters**: Use `application/usecase` for entries and `domain/port/out` for exits. 
3. **Decoupling**: Services must NOT import repositories or services from other modules. They must use a local `Port` in their own `domain/port/out`, implemented by an `outbound` adapter.
4. **DTO Immortality**: Always use Java `record`s for Response DTOs to ensure immutability.
5. **Standard Naming**: Package names must be singular (e.g., `service` not `services`).

---

# 🚀 REST API Endpoint Standards (MANDATORY)

## Controller Structure Rules

### 1. Base URL Pattern
**STRICT FORMAT**: `/api/v{version}/{resource-plural}`

Examples:
- ✅ `/api/v1/products`
- ✅ `/api/v1/categories`
- ✅ `/api/v1/brands`
- ❌ `/api/product` (missing version and not plural)
- ❌ `/api/v1/product` (not plural)

### 2. HTTP Methods & Endpoint Mapping

#### GET Endpoints
- **List All**: `GET /api/v1/{resources}` → `@GetMapping`
  - Method name: `getAll()` or `list()`
  - Returns: `ResponseEntity<ApiReturn<List<{Resource}Response>>>`
  
- **Get By ID**: `GET /api/v1/{resources}/{id}` → `@GetMapping("/{id}")`
  - Method name: `getById(@PathVariable Long id)`
  - Returns: `ResponseEntity<ApiReturn<{Resource}Response>>`
  - Must throw `{Resource}NotFoundException` if not found

#### POST Endpoints
- **Create**: `POST /api/v1/{resources}` → `@PostMapping`
  - Method name: `create(@Valid @RequestBody {Resource}Request request)`
  - Returns: `ResponseEntity<ApiReturn<{Resource}Response>>`
  - Status: `HttpStatus.CREATED` (201)
  - Must include validation with `@Valid`

#### PUT Endpoints
- **Full Update**: `PUT /api/v1/{resources}/{id}` → `@PutMapping("/{id}")`
  - Method name: `update(@PathVariable Long id, @Valid @RequestBody {Resource}Request request)`
  - Returns: `ResponseEntity<ApiReturn<{Resource}Response>>`
  - Status: `HttpStatus.OK` (200)
  - Must validate ID existence first

#### PATCH Endpoints
- **Partial Update**: `PATCH /api/v1/{resources}/{id}/status` → `@PatchMapping("/{id}/status")`
  - Method name: `updateStatus(@PathVariable Long id, @RequestParam Integer status)`
  - Returns: `ResponseEntity<ApiReturn<{Resource}Response>>`
  - Use for single field updates (status, activation, etc.)
  - Status: `HttpStatus.OK` (200)

#### DELETE Endpoints
- **Delete**: `DELETE /api/v1/{resources}/{id}` → `@DeleteMapping("/{id}")`
  - Method name: `delete(@PathVariable Long id)`
  - Returns: `ResponseEntity<ApiReturn<String>>`
  - Status: `HttpStatus.OK` (200)
  - Message: "Resource deleted successfully"

### 3. Controller Class Structure (MANDATORY TEMPLATE)

```java
@RestController
@RequestMapping("/api/v1/{resources}")
@Tag(name = "{Resource} Management", description = "Endpoints for {Resource} CRUD operations")
@RequiredArgsConstructor
public class {Resource}Controller {

    private final {Resource}UseCase {resource}UseCase;
    private final {Resource}Mapper {resource}Mapper;

    @GetMapping
    public ResponseEntity<ApiReturn<List<{Resource}Response>>> getAll() {
        List<{Resource}> {resources} = {resource}UseCase.getAll();
        List<{Resource}Response> response = {resource}Mapper.toResponseList({resources});
        return ResponseEntity.ok(ApiReturn.success(response, "{Resources} retrieved successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiReturn<{Resource}Response>> getById(@PathVariable Long id) {
        {Resource} {resource} = {resource}UseCase.getById(id);
        {Resource}Response response = {resource}Mapper.toResponse({resource});
        return ResponseEntity.ok(ApiReturn.success(response, "{Resource} retrieved successfully"));
    }

    @PostMapping
    public ResponseEntity<ApiReturn<{Resource}Response>> create(@Valid @RequestBody {Resource}Request request) {
        {Resource} {resource} = {resource}Mapper.toDomain(request);
        {Resource} created = {resource}UseCase.create({resource});
        {Resource}Response response = {resource}Mapper.toResponse(created);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiReturn.success(response, "{Resource} created successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiReturn<{Resource}Response>> update(
            @PathVariable Long id,
            @Valid @RequestBody {Resource}Request request) {
        {Resource} {resource} = {resource}Mapper.toDomain(request);
        {Resource} updated = {resource}UseCase.update(id, {resource});
        {Resource}Response response = {resource}Mapper.toResponse(updated);
        return ResponseEntity.ok(ApiReturn.success(response, "{Resource} updated successfully"));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiReturn<{Resource}Response>> updateStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        {Resource} updated = {resource}UseCase.updateStatus(id, status);
        {Resource}Response response = {resource}Mapper.toResponse(updated);
        return ResponseEntity.ok(ApiReturn.success(response, "{Resource} status updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiReturn<String>> delete(@PathVariable Long id) {
        {resource}UseCase.delete(id);
        return ResponseEntity.ok(ApiReturn.success(null, "{Resource} deleted successfully"));
    }
}
```

### 4. Naming Conventions for Methods

| HTTP Method | Controller Method Name | UseCase Method Name |
|-------------|------------------------|---------------------|
| GET (all)   | `getAll()` or `list()` | `getAll()` |
| GET (one)   | `getById(Long id)` | `getById(Long id)` |
| POST        | `create(Request)` | `create(Domain)` |
| PUT         | `update(Long id, Request)` | `update(Long id, Domain)` |
| PATCH       | `update{Field}(Long id, Type value)` | `update{Field}(Long id, Type value)` |
| DELETE      | `delete(Long id)` | `delete(Long id)` |

### 5. Response Format (ApiReturn Wrapper)

**ALL endpoints MUST return `ApiReturn<T>` wrapper:**

```java
public record ApiReturn<T>(
    boolean success,
    T data,
    String message,
    String timestamp
) {
    public static <T> ApiReturn<T> success(T data, String message) {
        return new ApiReturn<>(true, data, message, LocalDateTime.now().toString());
    }
}
```

### 6. Validation Rules

- **Request DTOs**: Must use `@Valid` annotation on `@RequestBody`
- **Required Fields**: Use `@NotNull`, `@NotBlank`, `@NotEmpty` in Request classes
- **Email Fields**: Use `@Email` validation
- **Size Limits**: Use `@Size(min=x, max=y)` for strings
- **Pattern Matching**: Use `@Pattern(regexp="...")` when needed

Example:
```java
public record ProductRequest(
    @NotBlank(message = "Name is required")
    @Size(min = 3, max = 100, message = "Name must be between 3 and 100 characters")
    String name,

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    Double price,

    @NotNull(message = "Status is required")
    Integer status
) {}
```

### 7. Error Handling

- Controllers must NOT handle exceptions internally
- Let `@RestControllerAdvice` handle all exceptions globally
- Domain exceptions (e.g., `ProductNotFoundException`) are thrown from services
- Validation errors are automatically handled by Spring (`@Valid`)

### 8. OpenAPI Documentation

**Every endpoint MUST have:**
- `@Operation(summary = "...")` - Brief description
- `@ApiResponse` annotations for status codes
- Controller class must have `@Tag` annotation

Example:
```java
@Operation(
    summary = "Get product by ID",
    description = "Retrieves a single product by its unique identifier"
)
@ApiResponses({
    @ApiResponse(responseCode = "200", description = "Product found"),
    @ApiResponse(responseCode = "404", description = "Product not found")
})
@GetMapping("/{id}")
public ResponseEntity<ApiReturn<ProductResponse>> getById(@PathVariable Long id) {
    // implementation
}
```

### 9. What NOT to Do (Common Violations)

❌ **NEVER** inject repositories directly into controllers
❌ **NEVER** return domain models directly (always use Response DTOs)
❌ **NEVER** create endpoints without versioning (`/api/v1/`)
❌ **NEVER** use singular resource names in URLs (`/product` → should be `/products`)
❌ **NEVER** create custom HTTP methods (use standard GET, POST, PUT, PATCH, DELETE)
❌ **NEVER** return different response structures between endpoints
❌ **NEVER** put business logic in controllers (only orchestration)
❌ **NEVER** skip `@Valid` annotation on request bodies
❌ **NEVER** use primitive types for IDs (use `Long`, not `long`)
❌ **NEVER** return `void` (always return `ResponseEntity<ApiReturn<T>>`)

---
