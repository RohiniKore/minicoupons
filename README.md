# MiniCoupon - Coupon & Discount Engine REST API

MiniCoupon is a production-grade, backend-only REST API built using **Spring Boot 3.x** (with parent version `4.1.0` dynamically managing stable versions), **PostgreSQL**, and **Spring Security + JWT**. 

The engine exposes endpoints for coupon management, coupon validation, best coupon selection, and secure coupon checkout.

---

## Technical Stack & Package Structure
- **Language & Framework**: Java 17+, Spring Boot 3.x / 4.1.0
- **Database**: PostgreSQL (for production/runtime), H2 (for in-memory unit/integration tests)
- **Security**: Spring Security + Stateless JWT Bearer Auth
- **ORM & Concurrency**: Spring Data JPA / Hibernate with Pessimistic Write Locking (`SELECT ... FOR UPDATE`)
- **JSON Serialization**: Jackson with custom ObjectMapper config for standard API responses
- **Mappers & Boilerplate**: MapStruct for Entity-DTO mappings, Lombok to reduce code churn

### Modular Package Structure
Following modern clean-architecture practices:
```
com.example.minicoupon
├── config
│   ├── CorsConfig.java
│   └── SecurityConfig.java
├── exception
│   ├── CouponNotFoundException.java
│   ├── CouponUsageLimitExceededException.java
│   ├── CouponValidationException.java
│   └── GlobalExceptionHandler.java
├── module
│   ├── coupon
│   │   ├── controller
│   │   │   └── CouponController.java
│   │   ├── dto
│   │   │   ├── CouponBestRequest.java
│   │   │   ├── CouponBestResponse.java
│   │   │   ├── CouponRequest.java
│   │   │   ├── CouponResponse.java
│   │   │   ├── CouponUsageDetailResponse.java
│   │   │   ├── CouponValidateRequest.java
│   │   │   └── CouponValidateResponse.java
│   │   ├── entity
│   │   │   ├── Coupon.java
│   │   │   └── CouponType.java
│   │   ├── mapper
│   │   │   └── CouponMapper.java
│   │   └── service
│   │       ├── CouponService.java
│   │       └── CouponValidationResult.java
│   ├── order
│   │   ├── controller
│   │   │   └── CheckoutController.java
│   │   ├── dto
│   │   │   ├── CheckoutRequest.java
│   │   │   └── CheckoutResponse.java
│   │   ├── entity
│   │   │   └── CouponUsage.java
│   │   ├── mapper
│   │   │   └── CouponUsageMapper.java
│   │   └── service
│   │       └── CheckoutService.java
│   └── user
│       ├── controller
│       │   └── AuthController.java
│       ├── dto
│       │   ├── AuthResponse.java
│       │   ├── LoginRequest.java
│       │   └── RegisterRequest.java
│       ├── entity
│       │   └── User.java
│       ├── repository
│       │   └── UserRepository.java
│       └── service
│           └── UserService.java
├── security
│   ├── JwtAuthenticationEntryPoint.java
│   ├── JwtAuthenticationFilter.java
│   ├── JwtTokenProvider.java
│   └── UserDetailsServiceImpl.java
└── util
    └── ApiResponse.java
```

---

## Design Assumptions & Decisions

### 1. Today's Date
- Coupon validity evaluated using Server time `LocalDate.now()` compared against `validFrom` and `validTo` dates inclusively.

### 2. Rounding Conventions
- Monetary and percentage values use `BigDecimal` exclusively.
- All final math outputs are rounded to **2 decimal places** using `RoundingMode.HALF_UP` to prevent floating-point representation bugs in JSON payloads.

### 3. Response Envelope Shape
All API payloads use a unified response wrapper:
```json
{
  "success": true,
  "data": { ... },
  "error": null
}
```
In case of errors, the payload shape is:
```json
{
  "success": false,
  "data": null,
  "error": "Error reason/description"
}
```

### 4. Concurrency Strategy
- Double-submission and limit-exceeded race conditions are solved via **Pessimistic Write Locking (`SELECT ... FOR UPDATE`)**.
- When `CheckoutService.checkout` starts, it queries the coupon using `@Lock(LockModeType.PESSIMISTIC_WRITE)`.
- Concurrent transactions attempting to read/lock the same coupon code block until the active transaction completes.
- In-transaction validation re-evaluates usage counts immediately before inserting the `CouponUsage` record, raising `409 Conflict` (via `CouponUsageLimitExceededException`) if limits are breached.

---

## Setup & Running Locally

### Prerequisites
- JDK 17 or higher (tested successfully up to JDK 25)
- PostgreSQL running locally

### 1. Database Creation
Create a PostgreSQL database named `minicoupon`:
```sql
CREATE DATABASE minicoupon;
```

### 2. Configuration Settings
Update `d:\DASP\minicoupon\backend\src\main\resources\application.yml` with your PostgreSQL username and password:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/minicoupon
    username: postgres
    password: password
```

### 3. Building and Running the App
Navigate to the `backend` directory and run:
```bash
.\mvnw.cmd spring-boot:run
```

### 4. Running Automated Tests
To run unit and integration tests (which run in-memory using H2 database):
```bash
.\mvnw.cmd test
```

---

## Postman Collection usage
A complete collection is exported at `d:\DASP\minicoupon\minicoupon_postman_collection.json`.

1. **Import** the collection JSON into Postman.
2. Ensure you have a Postman environment selected containing:
   - `base_url`: `http://localhost:8080`
   - `jwt_token`: Leave blank (automatically set by the Login request script).
3. First execute `Auth/Register User` and `Auth/Login User`.
4. The JWT token will automatically update in your Postman environment and be used for all subsequent requests.
