# 📜 Development & Quality Standards

This document defines the mandatory standards for any change implemented in this project. All developers (and agents) must strictly adhere to these rules.

---

## 🏗️ 1. Change Documentation Structure
Every non-trivial change must follow this architecture in its documentation:

- **Context**: Why is this change being made? (Link to issue/requirement).
- **Technical Decision**: What approach was taken and why (e.g., Flyway vs manual SQL).
- **Affected Components**: List of domains and layers touched.
- **Verification Proof**: Evidence of successful tests or manual validation.

---

## 🧪 2. Quality Gate: Test Coverage
- **Minimum Coverage**: **70%** (Line/Instruction coverage).
- **Verification**: Tests must be executed and coverage verified (e.g., via Jacoco) before any pull request or deployment.
- **Rule**: If a change drops the total coverage below 70%, it must include additional tests to compensate.

---

## 🗄️ 3. Database Migrations (Flyway)
Each Flyway migration script (`V__*.sql`) MUST have a corresponding entry in the documentation (or a dedicated `db/migration/README.md`):
- **Version**: `V1`, `V2`, etc.
- **Purpose**: What tables/columns are being changed.
- **Impact**: Potential downtime or breaking changes.
- **Rollback Strategy**: Instructions on how to undo the change manually (since Flyway Community doesn't support automatic undo).

---

## 📝 4. Documentation Strategy
- **Persistence**: Permanent documentation should be kept in the root `DOCUMENTATION.md` or specific domain docs.
- **Continuous Log**: A `CHANGELOG.md` must be maintained at the root, documenting every major change with the structure defined in section 1.
- **Obligation**: No change is considered "Complete" without its corresponding documentation update.

---

## 🏗️ 5. Architectural Compliance (Hexagonal Architecture)

All code changes must adhere to the **Hexagonal Architecture** standards defined in `DOCUMENTATION.md` and `.agent/rules/rules.md`. Violations will be rejected.

### Critical Rules:
1. **No Direct Repository Injection**: Controllers MUST NOT inject repositories. They must only inject UseCases.
2. **Port Usage**: Services must call domain Ports (interfaces in `domain/port/out/`), not concrete implementations.
3. **DTOs vs Domain**: Controllers receive/return DTOs (Request/Response records). Domain models NEVER leave the service layer.
4. **Dependency Direction**: All dependencies point inward. Domain layer has NO dependencies on infrastructure or frameworks.

---

## 🚀 6. REST API Endpoint Standards (MANDATORY)

### URL Structure Requirements:
- **Format**: `/api/v{version}/{resource-plural}`
- **Examples**: `/api/v1/products`, `/api/v1/brands`
- **Common Violations** ❌:
  - Missing version: `/api/products`
  - Singular resource: `/api/v1/product`
  - No standard prefix: `/products`

### HTTP Methods Usage:
| Operation | Method | Endpoint Pattern | Response Status |
|-----------|--------|------------------|-----------------|
| List All | GET | `/api/v1/{resources}` | 200 OK |
| Get One | GET | `/api/v1/{resources}/{id}` | 200 OK |
| Create | POST | `/api/v1/{resources}` | 201 CREATED |
| Full Update | PUT | `/api/v1/{resources}/{id}` | 200 OK |
| Partial Update | PATCH | `/api/v1/{resources}/{id}/status` | 200 OK |
| Delete | DELETE | `/api/v1/{resources}/{id}` | 200 OK |

### Controller Method Requirements:
1. **Return Type**: Always `ResponseEntity<ApiReturn<T>>`
2. **Validation**: Use `@Valid` on all `@RequestBody` parameters
3. **Naming**: Method names must match operation: `getAll()`, `getById()`, `create()`, `update()`, `delete()`
4. **No Logic**: Controllers only orchestrate. Business logic stays in services.
5. **Mapper Usage**: Always convert Domain ↔ DTO using mappers (never expose domain models)

### Response Wrapper:
All endpoints MUST return data wrapped in `ApiReturn<T>`:
```java
public record ApiReturn<T>(
    boolean success,
    T data,
    String message,
    String timestamp
)
```

### OpenAPI Documentation:
- Every controller class: `@Tag(name="...", description="...")`
- Every endpoint method: `@Operation(summary="...", description="...")`
- Document status codes: `@ApiResponse(responseCode="200", description="...")`

**For complete REST API standards and templates, see `.agent/rules/rules.md` section "REST API Endpoint Standards".**

---

## 🔒 7. Code Quality Enforcement

Before any commit or pull request:
1. ✅ Run tests: `mvn test` (all must pass)
2. ✅ Check coverage: `mvn jacoco:report` (minimum 70%)
3. ✅ Verify no violations of hexagonal architecture rules
4. ✅ Ensure all endpoints follow standard template
5. ✅ Update CHANGELOG.md with changes

---
