# 📋 Project Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [Unreleased]

### [Added]
#### Hybrid Security Architecture (Users Domain)
- **Context**: Decouple security technicalities from user identity while allowing RBAC + Direct Permissions.
- **Technical Decision**: Hexagonal Architecture. Auth domain for JWT/Spring Security, Users domain for Identity.
- **Affected Components**: `app.users`, `app.auth`.
- **Verification Proof**: Unit tests for `AuthService`, `UserController`, and `ProductController` passing. ArchUnit tests verifying domain isolation.

#### Development & Quality Standards
- **Context**: Ensure long-term maintainability and consistent documentation.
- **Technical Decision**: Establish mandatory 70% coverage and structured CHANGELOG.
- **Affected Components**: Root configuration and rules.
- **Verification Proof**: `DEVELOPMENT_STANDARDS.md` created and `.agent/rules.md` updated.

### [Fixed]
- Security context loading in Controller tests using `@MockBean` for `JwtUtils` and `@WithMockUser`.
- `spring-security-test` dependency added to `pom.xml`.
