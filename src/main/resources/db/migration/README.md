# 🗄️ Database Migrations Documentation

This directory contains the Flyway migration scripts that evolve the project's database schema.

## 📏 Naming Convention
Scripts must follow the Flyway pattern: `V<Version>__<Description>.sql` (e.g., `V1__Create_users_table.sql`).

## 📜 Migration Log

### [V1] - Create Security Schema
- **Purpose**: Implement the 5-table structure for RBAC and Direct Permissions (`auth_roles`, `auth_permissions`, `auth_user_roles`, `auth_role_permissions`, `auth_user_permissions`).
- **Dependencies**: Depends on the existing `users` table.
- **Impact**: Initial setup, no data loss.

### [V2] - Seed Security Data
- **Purpose**: Insert initial `ROLE_ADMIN`, `ROLE_USER` and basic permissions.
- **Dependencies**: Requires V1.
- **Impact**: Populates system with default access controls.

### [V3] - Create Token Blacklist Table
- **Purpose**: Implement JWT token blacklist for secure logout functionality. Stores invalidated tokens to prevent reuse after logout.
- **Dependencies**: None (standalone table).
- **Impact**: Enables enterprise-level logout security. Tokens are permanently invalidated upon logout.
- **Technical Decision**: Token blacklist chosen over stateless-only approach for enhanced security in enterprise environments.
- **Rollback Strategy**: 
  ```sql
  DROP TABLE IF EXISTS token_blacklist;
  ```
  **Warning**: Rollback will disable logout functionality. All active sessions will remain valid until token expiration.
- **Performance**: Indexed on `token` (for fast lookups) and `expires_at` (for efficient cleanup). Scheduled task removes expired tokens daily at 2 AM.

---
*Note: Every time a new migration is added, it MUST be documented here following the same structure.*
