-- ============================================================
--   Delulu Foods - MySQL Database Initialization Script
--   Run this ONCE before starting the application.
--   Each microservice manages its own schema via JPA (ddl-auto: update)
--   This script only creates the databases.
-- ============================================================

-- Auth Service DB
CREATE DATABASE IF NOT EXISTS delulu_auth
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- User Service DB
CREATE DATABASE IF NOT EXISTS delulu_users
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Restaurant Service DB
CREATE DATABASE IF NOT EXISTS delulu_restaurants
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Order Service DB
CREATE DATABASE IF NOT EXISTS delulu_orders
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Payment Service DB
CREATE DATABASE IF NOT EXISTS delulu_payments
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Delivery Service DB
CREATE DATABASE IF NOT EXISTS delulu_delivery
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Notification Service DB
CREATE DATABASE IF NOT EXISTS delulu_notifications
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Verify all databases were created
SHOW DATABASES LIKE 'delulu_%';

-- ============================================================
--   Seed Data (optional — run after first application startup)
--   JPA will have created all tables by then.
-- ============================================================

USE delulu_auth;

-- Admin account (password: Admin@1234 - BCrypt hashed)
INSERT IGNORE INTO auth_accounts (email, password_hash, role, is_active, is_email_verified, created_at, updated_at)
VALUES (
    'admin@delulufoods.com',
    '$2a$12$9cBFjhiNGXCHHuOLiL0kMOV1Hp1f0Ri9bMqbAjNMXGCJeW5I7D9W2',
    'ADMIN',
    true,
    true,
    NOW(),
    NOW()
);

USE delulu_orders;

-- Sample coupons
INSERT IGNORE INTO coupons (
    code, description, coupon_type, discount_value, max_discount_amount,
    minimum_order_value, total_usage_limit, per_user_usage_limit,
    usage_count, is_active, valid_from, valid_until, created_at, updated_at
) VALUES
(
    'WELCOME50',
    'Flat ₹50 off on your first order',
    'FLAT',
    50.0,
    NULL,
    149.0,
    1000,
    1,
    0,
    true,
    NOW(),
    DATE_ADD(NOW(), INTERVAL 1 YEAR),
    NOW(),
    NOW()
),
(
    'DELULU20',
    '20% off up to ₹100 on all orders',
    'PERCENTAGE',
    20.0,
    100.0,
    199.0,
    NULL,
    3,
    0,
    true,
    NOW(),
    DATE_ADD(NOW(), INTERVAL 6 MONTH),
    NOW(),
    NOW()
),
(
    'FREEDEL',
    'Free delivery on orders above ₹299',
    'FREE_DELIVERY',
    0.0,
    NULL,
    299.0,
    NULL,
    5,
    0,
    true,
    NOW(),
    DATE_ADD(NOW(), INTERVAL 3 MONTH),
    NOW(),
    NOW()
);
