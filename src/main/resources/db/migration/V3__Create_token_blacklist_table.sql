-- V3: Create Token Blacklist Table for JWT Logout

-- Token Blacklist Table
-- Purpose: Store invalidated JWT tokens to implement real logout functionality
-- Security: Prevents reuse of tokens after logout
CREATE TABLE token_blacklist (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    token VARCHAR(1000) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL,
    blacklisted_at DATETIME NOT NULL,
    expires_at DATETIME NOT NULL,
    INDEX idx_token (token),
    INDEX idx_expires_at (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Index explanation:
-- idx_token: Fast lookup when validating tokens in JwtAuthenticationFilter
-- idx_expires_at: Efficient cleanup of expired tokens by scheduled task
