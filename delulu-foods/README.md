# 🍔 Delulu Foods — Backend

> A production-grade food ordering platform backend built with Java, Spring Boot, and Microservices Architecture.

---

## Architecture Overview

```
                        ┌─────────────────┐
                        │  Client (Browser │
                        │  / Mobile App)  │
                        └────────┬────────┘
                                 │ HTTP Requests
                        ┌────────▼────────┐
                        │   API Gateway   │  :8080
                        │  (JWT Validate  │
                        │   + Routing)    │
                        └────┬──────┬─────┘
              ┌──────────────┘      └──────────────┐
     ┌────────▼──────┐                   ┌──────────▼────────┐
     │ auth-service  │ :8081             │  user-service     │ :8082
     │ (Login/Signup)│                   │  (Profile/Addr)   │
     └───────────────┘                   └───────────────────┘
     ┌───────────────┐                   ┌───────────────────┐
     │ restaurant-   │ :8083             │  order-service    │ :8084
     │ service       │                   │  (Cart + Orders)  │
     │ (Menu/Review) │                   └───────────────────┘
     └───────────────┘
     ┌───────────────┐                   ┌───────────────────┐
     │ payment-      │ :8085             │  delivery-service │ :8086
     │ service       │                   │  (Agents/Track)   │
     └───────────────┘                   └───────────────────┘
     ┌───────────────┐                   ┌───────────────────┐
     │ notification- │ :8087             │ service-registry  │ :8761
     │ service       │                   │ (Eureka Server)   │
     └───────────────┘                   └───────────────────┘
```

---

## Tech Stack

| Layer              | Technology                        |
|--------------------|-----------------------------------|
| Language           | Java 17                           |
| Framework          | Spring Boot 3.2.5                 |
| Architecture       | Microservices                     |
| Service Discovery  | Netflix Eureka                    |
| API Gateway        | Spring Cloud Gateway              |
| Security           | Spring Security + JWT (HS512)     |
| Database           | MySQL 8.x                         |
| ORM                | Spring Data JPA / Hibernate       |
| Inter-Service Comm | OpenFeign                         |
| Email              | Spring Mail + Thymeleaf Templates |
| Build Tool         | Maven                             |

---

## Service Ports

| Service              | Port |
|----------------------|------|
| service-registry     | 8761 |
| api-gateway          | 8080 |
| auth-service         | 8081 |
| user-service         | 8082 |
| restaurant-service   | 8083 |
| order-service        | 8084 |
| payment-service      | 8085 |
| delivery-service     | 8086 |
| notification-service | 8087 |

---

## Prerequisites

- Java 17+ ([Download](https://adoptium.net/))
- Maven 3.9+ ([Download](https://maven.apache.org/download.cgi))
- MySQL 8.x running on port `3306`
- (Optional) Postman for API testing

---

## Setup & Run

### Step 1 — Create MySQL Databases

```bash
mysql -u root -p9840 < docs/database-init.sql
```

Or run the SQL manually in MySQL Workbench / DBeaver.

---

### Step 2 — Configure Email (notification-service)

Edit `notification-service/src/main/resources/application.yml`:

```yaml
spring:
  mail:
    username: your-real-email@gmail.com
    password: your-gmail-app-password  # Use Gmail App Password, not your main password
```

> To generate a Gmail App Password: Google Account → Security → 2-Step Verification → App Passwords

---

### Step 3 — Start Services (ORDER MATTERS)

Open **9 separate terminals** and start each service in this order:

**Terminal 1 — Service Registry (start first, all others depend on it)**
```bash
cd service-registry
mvn spring-boot:run
# Wait until you see: Started ServiceRegistryApplication
# Visit: http://localhost:8761 to see Eureka dashboard
```

**Terminal 2 — API Gateway**
```bash
cd api-gateway
mvn spring-boot:run
```

**Terminal 3 — Auth Service**
```bash
cd auth-service
mvn spring-boot:run
```

**Terminal 4 — User Service**
```bash
cd user-service
mvn spring-boot:run
```

**Terminal 5 — Restaurant Service**
```bash
cd restaurant-service
mvn spring-boot:run
```

**Terminal 6 — Order Service**
```bash
cd order-service
mvn spring-boot:run
```

**Terminal 7 — Payment Service**
```bash
cd payment-service
mvn spring-boot:run
```

**Terminal 8 — Delivery Service**
```bash
cd delivery-service
mvn spring-boot:run
```

**Terminal 9 — Notification Service**
```bash
cd notification-service
mvn spring-boot:run
```

---

### Step 4 — Verify All Services Are Up

Visit Eureka dashboard: **http://localhost:8761**

You should see all 8 services registered (gateway doesn't register itself):
- AUTH-SERVICE
- USER-SERVICE
- RESTAURANT-SERVICE
- ORDER-SERVICE
- PAYMENT-SERVICE
- DELIVERY-SERVICE
- NOTIFICATION-SERVICE

---

## Quick Start — Test with Postman/curl

### 1. Register a Customer
```bash
curl -X POST http://localhost:8080/api/v1/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"email":"customer@test.com","password":"Test@1234","role":"CUSTOMER"}'
```

### 2. Login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"customer@test.com","password":"Test@1234"}'
```
Copy the `accessToken` from the response.

### 3. Create Profile
```bash
curl -X POST http://localhost:8080/api/v1/users/profile \
  -H "Authorization: Bearer <YOUR_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"firstName":"John","lastName":"Doe","phone":"9876543210"}'
```

### 4. Register a Chef & Restaurant
```bash
# Register Chef
curl -X POST http://localhost:8080/api/v1/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"email":"chef@test.com","password":"Test@1234","role":"CHEF"}'

# Login as Chef (get chef token)
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"chef@test.com","password":"Test@1234"}'

# Register Restaurant
curl -X POST http://localhost:8080/api/v1/restaurants \
  -H "Authorization: Bearer <CHEF_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "name":"Biryani Palace","cuisineType":"Biryani",
    "addressLine":"12 MG Road","city":"Bangalore",
    "state":"Karnataka","pincode":"560025",
    "minimumOrderValue":149,"deliveryFee":30
  }'
```

### 5. Admin Approves Restaurant
```bash
# Login as Admin (use seeded admin account)
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@delulufoods.com","password":"Admin@1234"}'

curl -X PUT http://localhost:8080/api/v1/restaurants/1/approve \
  -H "Authorization: Bearer <ADMIN_TOKEN>"
```

---

## Project Structure

```
delulu-foods/
├── pom.xml                         ← Parent POM
├── README.md                       ← This file
├── docs/
│   ├── API-DOCUMENTATION.md        ← Full API reference
│   └── database-init.sql           ← DB creation + seed data
│
├── service-registry/               ← Eureka Server
├── api-gateway/                    ← Gateway + JWT filter
│
├── auth-service/                   ← Login, Signup, JWT, Refresh
│   └── entity/AuthAccount, RefreshToken
│
├── user-service/                   ← Profile, Addresses, Wallet
│   └── entity/UserProfile, DeliveryAddress
│
├── restaurant-service/             ← Restaurant, Menu, Reviews
│   └── entity/Restaurant, MenuCategory, MenuItem, RestaurantReview
│
├── order-service/                  ← Cart, Orders, Coupons
│   └── entity/Cart, CartItem, FoodOrder, OrderItem, Coupon
│
├── payment-service/                ← Payments, Refunds, Webhooks
│   └── entity/PaymentTransaction
│
├── delivery-service/               ← Agents, Tracking, Location
│   └── entity/DeliveryAgent, DeliveryTracking, TrackingEvent
│
└── notification-service/           ← In-app + Email notifications
    └── entity/Notification, EmailLog
    └── templates/email/            ← Thymeleaf HTML email templates
```

---

## Database Schema (per service)

| Service              | Database              | Key Tables                                              |
|----------------------|-----------------------|---------------------------------------------------------|
| auth-service         | delulu_auth           | auth_accounts, refresh_tokens                          |
| user-service         | delulu_users          | user_profiles, delivery_addresses                      |
| restaurant-service   | delulu_restaurants    | restaurants, menu_categories, menu_items, restaurant_reviews |
| order-service        | delulu_orders         | carts, cart_items, food_orders, order_items, coupons   |
| payment-service      | delulu_payments       | payment_transactions                                   |
| delivery-service     | delulu_delivery       | delivery_agents, delivery_tracking, tracking_events    |
| notification-service | delulu_notifications  | notifications, email_logs                              |

---

## User Roles & Permissions

| Role       | Can Do                                                           |
|------------|------------------------------------------------------------------|
| `CUSTOMER` | Browse, search, add to cart, place orders, review, track        |
| `CHEF`     | Register restaurant, manage menu, view & update order status     |
| `RIDER`    | Register as agent, go online/offline, update location, deliver  |
| `ADMIN`    | Approve restaurants, manage coupons, push notifications, refunds|

---

## Security Flow

```
Client → API Gateway
         ↓
    Validate JWT (HS512)
         ↓
    Extract: userId, email, role
         ↓
    Inject headers:
      X-Delulu-User-Id
      X-Delulu-User-Email
      X-Delulu-User-Role
         ↓
    Forward to microservice
         ↓
    Service reads identity from headers
    (no JWT re-parsing needed per service)
```

**JWT Tokens:**
- Access Token: 15 minutes TTL
- Refresh Token: 7 days TTL (single active per user, rotated on each refresh)

---

## Build All Services at Once

```bash
cd delulu-foods
mvn clean install -DskipTests
```

---

## Common Issues & Fixes

| Problem                              | Fix                                                         |
|--------------------------------------|-------------------------------------------------------------|
| Service won't start                  | Make sure service-registry (Eureka) is running first        |
| `Connection refused` to MySQL        | Check MySQL is running on port 3306 with user `root`        |
| Email not sending                    | Check SMTP credentials in notification-service config       |
| 401 on protected endpoints           | Include `Authorization: Bearer <token>` header              |
| 503 Service Unavailable              | Target microservice is down — check its terminal logs       |
| Port already in use                  | Kill the process using that port or change port in yml      |

---

*Built with ❤️ for learning and portfolio purposes.*
