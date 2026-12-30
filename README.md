# CareConnect — Elderly Healthcare Companion Platform

CareConnect is a full-stack web application that enables families to book verified care companions and transport for elderly parents' hospital visits, track each journey across a 5-stage lifecycle with pickup OTP verification, prevent companion double-booking, process payment verification, and leave post-trip ratings and feedback.

---

## Tech Stack

| Layer | Technologies |
| --- | --- |
| **Backend** | Java 17, Spring Boot 3.3.5, Spring Web, Spring Validation, Spring Security, Spring Data JPA |
| **Authentication** | Stateless JWT (`io.jsonwebtoken:jjwt` 0.12.6, HS256, BCrypt password hashing) |
| **Database** | MySQL 8 (`mysql-connector-j`), H2 in-memory (`MODE=MySQL` for `dev` profile and tests) |
| **Payments** | Razorpay Java SDK 1.4.6 + HMAC-SHA256 signature verification |
| **Frontend** | React 19, React Router DOM 7, Vite 8, `lucide-react`, `oxlint` |

---

## Project Structure

```text
Care_Connect/
├── backend/
│   ├── pom.xml                                  # Dependencies & Spring Boot `dev` profile (port 8081)
│   └── src/
│       ├── main/
│       │   ├── java/com/careconnect/
│       │   │   ├── CareConnectApplication.java
│       │   │   ├── config/
│       │   │   │   └── DataSeeder.java          # Seeds demo users/elders/companions in `dev` profile
│       │   │   ├── controller/                  # Auth, Companion, Elder, Trip, Payment, Review REST APIs
│       │   │   ├── dto/                         # Request/response records & ApiResponse<T> wrapper
│       │   │   ├── entity/                      # JPA entities & Role, TripStatus, PaymentStatus enums
│       │   │   ├── exception/                   # ApiException & GlobalExceptionHandler
│       │   │   ├── repository/                  # JPA repositories + overlap & pessimistic-lock queries
│       │   │   ├── security/                    # SecurityConfig, JwtService, JwtAuthenticationFilter
│       │   │   └── service/                     # Business logic & role/state enforcement
│       │   └── resources/
│       │       ├── application.yml              # Default MySQL configuration (port 8080)
│       │       ├── application-dev.yml          # Zero-config H2 `dev` profile
│       │       └── db/schema.sql                # MySQL DDL reference schema
│       └── test/java/com/careconnect/
│           └── repository/TripRepositoryTest.java
└── frontend/
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── api.js                               # Fetch wrapper (defaults to http://localhost:8081)
        ├── AuthContext.jsx                      # JWT session state in localStorage
        ├── App.jsx                              # Routes & Family/Companion/Admin dashboards
        ├── App.css
        ├── index.css
        └── main.jsx
```

---

## Key Features & Architecture

### 1. Role-Based Access Control (`FAMILY`, `COMPANION`, `ADMIN`)
- Configured in `SecurityConfig` with stateless sessions (`SessionCreationPolicy.STATELESS`) and `JwtAuthenticationFilter`.
- Public endpoints: `/api/auth/**`, `GET /api/companions`, `GET /api/companions/{id}`, and `/h2-console/**`.
- Registration (`POST /api/auth/register`) allows `FAMILY` and `COMPANION` roles and rejects `ADMIN` registration with `403 Forbidden`.
- Service-level checks (`CurrentUserService`) enforce ownership and role permissions across elder profiles, companion profiles, trips, payments, and reviews.

### 2. 5-Stage Trip Lifecycle & Pickup OTP Verification
Trips follow a strict state machine in `TripService`:

```text
BOOKED ──(confirm)──▶ CONFIRMED ──(verify 6-digit OTP)──▶ PICKED_UP ──(hospital)──▶ AT_HOSPITAL ──(complete)──▶ COMPLETED
  │                       │                                   │                          │
  └───────────────────────┴───────────────(cancel by FAMILY/ADMIN)───────────────────────┴──▶ CANCELLED
```

- When a family books a trip, `TripService.book` generates a 6-digit `pickupOtp` using `SecureRandom`.
- `pickupOtp` is included in `TripResponse` **only** when the authenticated viewer has role `FAMILY`, and is hidden (`null`) from companions and admins.
- To transition from `CONFIRMED` to `PICKED_UP`, the assigned companion must submit the matching 6-digit OTP via `PATCH /api/trips/{id}/pickup`.
- Each stage records its timestamp (`bookedAt`, `confirmedAt`, `pickedUpAt`, `atHospitalAt`, `completedAt`, `cancelledAt`).

### 3. Double-Booking Prevention & Fare Calculation
- During booking, `CompanionProfileRepository.findWithLockById` acquires a `PESSIMISTIC_WRITE` lock on the companion profile so concurrent requests serialize cleanly.
- `TripRepository.hasOverlappingTrip` checks for any existing trip for that companion where `status NOT IN (CANCELLED, COMPLETED)` and `scheduledStart < requestedEnd AND scheduledEnd > requestedStart`. Overlapping bookings fail with `409 Conflict`.
- Duration is billed in whole hours rounded up: `(minutes + 59) / 60 * hourlyRate`.

### 4. Payment Order & Signature Verification (`PaymentService`)
- `POST /api/trips/{tripId}/payments/order` creates a `Payment` record in `INR` with status `CREATED` and a unique `razorpayOrderId`.
- `POST /api/trips/{tripId}/payments/verify` computes `HMAC-SHA256(razorpayOrderId + "|" + razorpayPaymentId, app.razorpay.key-secret)` and compares it against `razorpaySignature`:
  - Valid signature → sets payment status to `PAID` and records `paidAt`.
  - Invalid signature → marks payment `FAILED` (persisted via `noRollbackFor = ApiException.class`) and returns `400 Bad Request`.

### 5. Post-Trip Ratings & Reviews (`ReviewService`)
- Once a trip reaches `COMPLETED`, the trip's family user can submit one review (`rating` 1–5 and optional `comment` up to 600 characters).
- Submitting a review recalculates and persists `CompanionProfile.averageRating` and `CompanionProfile.totalReviews`.

---

## Database Schema

Defined by JPA entities and mirrored in `backend/src/main/resources/db/schema.sql`:
- **`users`**: `id`, `full_name`, `email`, `password_hash`, `phone`, `role`, `active`, `created_at`
- **`companion_profiles`**: `id`, `user_id` (unique FK), `vehicle_model`, `vehicle_number`, `languages`, `city`, `hourly_rate`, `bio`, `verified`, `available`, `average_rating`, `total_reviews`
- **`elder_profiles`**: `id`, `family_user_id` (FK), `full_name`, `age`, `mobility_notes`, `medical_conditions`, `emergency_contact`, `home_address`
- **`trips`**: `id`, `family_user_id`, `elder_id`, `companion_id`, `pickup_address`, `hospital_name`, `hospital_address`, `scheduled_start`, `scheduled_end`, `special_instructions`, `status`, `pickup_otp`, `total_fare`, stage timestamps, and composite index `idx_trips_companion_window`
- **`payments`**: `id`, `trip_id` (unique FK), `razorpay_order_id`, `razorpay_payment_id`, `razorpay_signature`, `amount`, `currency`, `status`, `created_at`, `paid_at`
- **`reviews`**: `id`, `trip_id` (unique FK), `family_user_id`, `companion_id`, `rating`, `comment`, `created_at`

---

## REST API Reference

All endpoints return `ApiResponse<T>` (`{ "data": ..., "message": "..." }`). Errors return `{ "timestamp", "status", "message" }` (or `"errors"` map for bean validation failures).

| Method | Endpoint | Auth / Role | Description |
| --- | --- | --- | --- |
| `POST` | `/api/auth/register` | Public | Register as `FAMILY` or `COMPANION` |
| `POST` | `/api/auth/login` | Public | Authenticate and receive JWT `accessToken` |
| `GET` | `/api/companions` | Public | List verified & available companions |
| `GET` | `/api/companions/{id}` | Public | Get companion details |
| `POST` | `/api/companions` | `COMPANION` | Create companion profile (starts unverified) |
| `PATCH` | `/api/companions/{id}/verify` | `ADMIN` | Verify a companion profile |
| `POST` | `/api/elders` | `FAMILY` | Create an elder profile |
| `GET` | `/api/elders` | `FAMILY` | List current family's elder profiles |
| `POST` | `/api/trips` | `FAMILY` | Book a trip (locks companion & checks overlap) |
| `GET` | `/api/trips` | Authenticated | List trips scoped to role (`FAMILY`, `COMPANION`, or all for `ADMIN`) |
| `GET` | `/api/trips/{id}` | Authenticated | Get trip details (visible to owner, assigned companion, or `ADMIN`) |
| `PATCH` | `/api/trips/{id}/confirm` | Assigned `COMPANION` | `BOOKED` → `CONFIRMED` |
| `PATCH` | `/api/trips/{id}/pickup` | Assigned `COMPANION` | Verify 6-digit OTP (`CONFIRMED` → `PICKED_UP`) |
| `PATCH` | `/api/trips/{id}/hospital` | Assigned `COMPANION` | `PICKED_UP` → `AT_HOSPITAL` |
| `PATCH` | `/api/trips/{id}/complete` | Assigned `COMPANION` | `AT_HOSPITAL` → `COMPLETED` |
| `PATCH` | `/api/trips/{id}/cancel` | `FAMILY` owner / `ADMIN` | Cancel non-completed trip (`CANCELLED`) |
| `POST` | `/api/trips/{tripId}/payments/order` | `FAMILY` owner / `ADMIN` | Create payment order for trip |
| `POST` | `/api/trips/{tripId}/payments/verify` | `FAMILY` owner / `ADMIN` | Verify Razorpay payment HMAC signature |
| `POST` | `/api/trips/{tripId}/review` | `FAMILY` owner | Submit 1–5 rating & comment for `COMPLETED` trip |

### Frontend Coverage Note
The React UI currently covers landing & authentication (`/`, `/login`, `/register`), the public companion directory (`/companions`), the **Family Dashboard** (manage elder profiles, book trips, view trip status and pickup OTP), and the **Companion Dashboard** (create profile, confirm trips, verify pickup OTP, mark hospital arrival, complete trips). Backend endpoints for admin companion verification, trip cancellation, payment order/verification, and post-trip reviews are exposed via the REST API, while `AdminDashboard` currently displays an informational notice.

---

## Setup & Running Locally

### Prerequisites
- **Java 17+**
- **Apache Maven 3.9+**
- **Node.js 20+** and **npm**
- **MySQL 8.0** *(optional — not required when using the `dev` profile)*

### Option A: Quick Start (`dev` Profile with H2 In-Memory DB)
The Maven `dev` profile runs the backend on port `8081` (matching `frontend/src/api.js`) with an H2 database in MySQL compatibility mode and seeds sample accounts via `DataSeeder`.

**1. Start the Backend (`Terminal 1`):**
```powershell
cd backend
mvn spring-boot:run -Pdev
```

**2. Start the Frontend (`Terminal 2`):**
```powershell
cd frontend
npm install
npm run dev -- --port 5173
```

**3. Open the App:**
Visit `http://localhost:5173` (H2 console is also available at `http://localhost:8081/h2-console`).

#### Seeded Demo Accounts (`dev` profile only)
| Role | Email | Password | Notes |
| --- | --- | --- | --- |
| **Family** | `meera@careconnect.in` | `Family@123` | Includes elder profile *Raghavan Nair* |
| **Companion** | `ananya@careconnect.in` | `Care@123` | Verified companion (Bengaluru) |
| **Companion** | `rajesh@careconnect.in` | `Care@123` | Verified companion (Bengaluru) |
| **Admin** | `admin@careconnect.in` | `Admin@123` | Administrator access |

---

### Option B: Running with MySQL
By default (`application.yml`), the backend runs on port `8080` and connects to `jdbc:mysql://localhost:3306/careconnect`.

1. Ensure MySQL is running (optionally run `backend/src/main/resources/db/schema.sql`, or let Hibernate `ddl-auto: update` create the tables).
2. Configure environment variables as needed:
   - `DB_URL` (default `jdbc:mysql://localhost:3306/careconnect?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`)
   - `DB_USERNAME` (default `root`)
   - `DB_PASSWORD` (default `root`)
   - `JWT_SECRET` (override with a 32+ character secret in production)
   - `CORS_ORIGINS` (default `http://localhost:5173,http://localhost:3000`)
   - `RAZORPAY_KEY_ID`, `RAZORPAY_KEY_SECRET`, `RAZORPAY_SIMULATION`
3. Start the backend and point the frontend to port `8080`:
```powershell
# Terminal 1 (Backend on 8080)
cd backend
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
mvn spring-boot:run

# Terminal 2 (Frontend pointing to 8080)
cd frontend
$env:VITE_API_URL="http://localhost:8080"
npm install
npm run dev -- --port 5173
```

---

## Testing & Verification

```powershell
# Backend unit/integration tests (runs with `dev` H2 profile)
cd backend
mvn test

# Frontend lint & production build
cd frontend
npm run lint
npm run build
```
