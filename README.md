<div align="center">

# 🛞 Car Sharing Service

**A REST API for a car sharing service, built with Spring Boot.**

[![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-JWT-6DB33F?logo=springsecurity&logoColor=white)](https://spring.io/projects/spring-security)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Liquibase](https://img.shields.io/badge/Liquibase-schema%20migrations-2962FF?logo=liquibase&logoColor=white)](https://www.liquibase.org/)
[![Stripe](https://img.shields.io/badge/Stripe-payments-635BFF?logo=stripe&logoColor=white)](https://stripe.com/)
[![Telegram](https://img.shields.io/badge/Telegram-notifications-26A5E4?logo=telegram&logoColor=white)](https://core.telegram.org/bots)
[![Docker](https://img.shields.io/badge/Docker-ready-2496ED?logo=docker&logoColor=white)](https://www.docker.com/)
[![Build](https://github.com/Constantin-Haranskiy/car-sharing-service/actions/workflows/ci.yml/badge.svg)](https://github.com/Constantin-Haranskiy/car-sharing-service/actions)
[![License](https://img.shields.io/badge/license-unspecified-lightgrey)](#)

[Overview](#-overview) •
[Domain Model](#-domain-model) •
[Model Diagram](#-model-diagram) •
[User Stories](#-user-stories) •
[Tech Stack](#%EF%B8%8F-tech-stack) •
[Architecture](#-architecture) •
[API](#-api-reference) •
[Getting Started](#-getting-started) •
[Testing](#-testing) •

</div>

---

## 📖 Overview

There is a car sharing service in the city where cars are rented and paid for based on rental duration, but the whole
thing is still run on paper: no one can check which cars are actually available, payments only happen in cash, and
the administration has no way of knowing who returned a car on time and who didn't.

This project replaces that paper trail with an online management system. Customers can browse the fleet, rent a car,
and pay for it online. Managers can manage the fleet, track rentals, and get notified — automatically, in Telegram —
the moment something needs their attention: a new rental, an overdue return, or a successful payment.

## 🗂️ Domain Model

The application is built around five core entities:

| Entity | Responsibility |
|---|---|
| **`Car`** | A car model available in the fleet — brand, model, type, daily fee, and how many units are currently in stock |
| **`User`** | A registered account — authentication credentials plus personal details |
| **`Role`** | A permission level assigned to a user (`CUSTOMER` or `MANAGER`) |
| **`Rental`** | A single rental — which car, which user, when it started, when it's due back, and when it actually came back |
| **`Payment`** | A Stripe checkout session tied to a rental — either the rental fee itself or a fine for a late return |

```
User ──1:N── Rental ──N:1── Car
 │              │
 └──N:1──┐      └──1:1── Payment
        Role
```

## 🗺️ Model Diagram
```mermaid
classDiagram
    direction LR

    class User {
        -Long id
        -String email
        -String firstName
        -String lastName
        -String password
        -Role role
        -Boolean isDeleted

        +getAuthorities() Collection~GrantedAuthority~
        +getUsername() String
        +isAccountNonExpired() boolean
        +isAccountNonLocked() boolean
        +isCredentialsNonExpired() boolean
        +isEnabled() boolean
        +isManager() Boolean
    }

    class Role {
        -Long id
        -RoleName name

        +getAuthority() String
    }

    class RoleName {
        <<enumeration>>
        CUSTOMER
        MANAGER
    }

    class Car {
        -Long id
        -String model
        -String brand
        -CarType type
        -int inventory
        -BigDecimal dailyFee
        -Boolean isDeleted

        +decrementInventory() void
        +incrementInventory() void
    }

    class CarType {
        <<enumeration>>
        SEDAN
        SUV
        HATCHBACK
        UNIVERSAL
    }

    class Rental {
        -Long id
        -LocalDate rentalDate
        -LocalDate returnDate
        -LocalDate actualReturnDate
        -Car car
        -User user

        +isRentOverdue() Boolean
    }

    class Payment {
        -Long id
        -PaymentStatus status
        -PaymentType type
        -Rental rental
        -String sessionUrl
        -String sessionId
        -BigDecimal amountToPay
    }

    class PaymentStatus {
        <<enumeration>>
        PENDING
        PAYED
    }

    class PaymentType {
        <<enumeration>>
        PAYMENT
        FINE
    }


    %% Relationships

    Role "1" <-- "0..*" User : role

    User "1" <-- "0..*" Rental : user
    Car "1" <-- "0..*" Rental : car

    Rental "1" <-- "0..1" Payment : rental

    Role --> RoleName : name
    Car --> CarType : type
    Payment --> PaymentStatus : status
    Payment --> PaymentType : type
```

## 👤 User Stories

Two kinds of people use this system, and the API's authorization rules are built directly around what each of them
needs to do.

### 🚗 Renter (`CUSTOMER`)

| Capability | Endpoint |
|---|---|
| Register a new account | `POST /auth/register` |
| Sign in to browse and rent | `POST /auth/login` |
| Browse the available fleet | `GET /cars` |
| View a single car in detail | `GET /cars/{id}` |
| View my own profile | `GET /users/me` |
| Update my own profile (incl. password) | `PATCH /users/me` |
| Rent a car (reserves it, drops its inventory by one) | `POST /rentals` |
| View my rentals, optionally filtered by active status | `GET /rentals?is_active=...` |
| View a single rental in detail | `GET /rentals/{id}` |
| Return a rental (frees the car back up) | `POST /rentals/{id}/return` |
| Pay for a rental, or pay a fine for a late return | `POST /payments` |
| View my own payments | `GET /payments` |

### 🛠️ Fleet manager (`MANAGER`)

| Capability | Endpoint |
|---|---|
| Add a new car to the fleet | `POST /cars` |
| Update a car's details or inventory | `PATCH /cars/{id}` |
| Remove a car from the fleet | `DELETE /cars/{id}` |
| Promote/demote a user's role | `POST /users/{id}/role` |
| View any customer's rentals by user id | `GET /rentals?user_id=...` |
| View any customer's payments by user id | `GET /payments?user_id=...` |
| Get a Telegram alert the moment a rental is created | *(automatic — no endpoint)* |
| Get a daily Telegram digest of overdue rentals | *(automatic — scheduled job)* |
| Get a Telegram alert on every successful payment | *(automatic — no endpoint)* |

> Note: browsing the fleet (`GET /cars`, `GET /cars/{id}`) and both Stripe redirect endpoints
> (`/payments/success/{sessionId}`, `/payments/cancel/{sessionId}`) are open to everyone, even unauthenticated
> visitors — everything else requires a valid JWT.

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| **Language / Runtime** | Java 17 |
| **Framework** | Spring Boot 4.1 (Web, Data JPA, Validation, Actuator) |
| **Security** | Spring Security + JJWT (stateless, `BCrypt` password hashing) |
| **Database** | MySQL 8 |
| **Schema migrations** | Liquibase (YAML changesets) |
| **Payments** | Stripe (`stripe-java`) — hosted checkout sessions, success/cancel redirects |
| **Notifications** | Telegram Bot API (`telegrambots-client`) + `@Scheduled` overdue-rental digest |
| **Object mapping** | MapStruct + Lombok |
| **API documentation** | springdoc-openapi (Swagger UI) |
| **Testing** | JUnit 5, Mockito, Spring `RestTestClient`, Testcontainers (MySQL) |
| **Code quality** | Checkstyle (enforced at `compile` phase — the build fails on violations) |
| **Containerization** | Docker + Docker Compose (app + MySQL, with remote debug port exposed) |
| **CI** | GitHub Actions (`mvn clean verify` on every push/PR) |

## 🏗️ Architecture

```
┌──────────────┐        JWT Bearer         ┌────────────────────────────┐
│   Client     │ ────────────────────────▶ │   JwtAuthenticationFilter  │
│ (Swagger UI, │                           └────────────────┬───────────┘
│  Postman...) │                                            │ sets SecurityContext
└──────────────┘                                            ▼
       ▲                                    ┌────────────────────────────┐
       │ redirect                           │  @PreAuthorize Controllers │
       │                                    │     Auth · User · Car ·    │
       │                                    │       Rental · Payment     │
       │                                    └──────────────┬─────────────┘
       │                                                   ▼
┌──────┴───────┐                            ┌────────────────────────────┐
│    Stripe    │ ◀── checkout session ───── │ Service layer (rental flow,│
│  (checkout)  │                            │ fine calculation, roles)   │
└──────────────┘                            └────────────────┬───────────┘
                                                             ▼
                                         MapStruct ◀── Entities ──▶ Spring Data JPA
                                                             │
                                                             ▼
                                             ┌────────────────────────────┐
                                             │ MySQL (Liquibase-managed)  │
                                             └────────────────────────────┘

┌──────────────┐   overdue digest / rental & payment alerts   ┌──────────┐
│  @Scheduled  │ ──────────────────────────────────────────▶  │ Telegram │
│  jobs +      │                                              │   Bot    │
│  services    │                                              └──────────┘
└──────────────┘
```

**Request flow:**
1. The client sends a request with a JWT in the `Authorization` header.
2. `JwtAuthenticationFilter` checks the token and identifies the user. No server-side sessions are used.
3. `@PreAuthorize` checks the user's role (`CUSTOMER` / `MANAGER`) before the controller method runs.
4. The controller calls a service, which applies business rules — inventory checks, fine calculation, ownership
   checks — and talks to the database through Spring Data JPA.
5. MapStruct converts between database entities and DTOs, so raw entities never get returned by the API.
6. Renting or paying for a car triggers a Telegram notification; a nightly `@Scheduled` job separately scans for
   overdue rentals and sends a digest.
7. If something goes wrong, a global exception handler returns a clean error response instead of a stack trace.

## 🔐 Authentication & Authorization

- **Register / Login** issue a signed JWT (`jjwt`) containing the user's identity; the secret and expiration are
  configurable via environment variables.
- Passwords are hashed with **BCrypt** — plaintext passwords never touch the database.
- Two roles are seeded via Liquibase: **`CUSTOMER`** (default on registration) and **`MANAGER`**.
- Authorization is enforced at the **method level** (`@EnableMethodSecurity` + `@PreAuthorize`), not just on the URL
  pattern, so each endpoint explicitly states who can call it.
- Publicly accessible without a token: `/auth/**`, `/swagger-ui/**`, `/v3/api-docs/**`, `/cars` + `/cars/**`, and the
  Stripe `/payments/success/**` / `/payments/cancel/**` redirect endpoints. Everything else requires authentication.

## 📡 API Reference

Interactive, always-up-to-date documentation is generated automatically at runtime via **Swagger UI**:

> 🔗 `http://localhost:8080/swagger-ui/index.html` (once the app is running)

### Endpoint summary

<details>
<summary><b>🔑 Authentication</b> — <code>/auth</code> (public)</summary>

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/auth/register` | Register a new user with the `CUSTOMER` role |
| `POST` | `/auth/login` | Authenticate and receive a JWT |

</details>

<details>
<summary><b>👤 Users</b> — <code>/users</code> (<code>CUSTOMER</code>, <code>MANAGER</code> for own profile · <code>MANAGER</code> to change roles)</summary>

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/users/me` | Get the current user's profile |
| `PATCH` | `/users/me` | Update the current user's profile, including password |
| `POST` | `/users/{id}/role` | Assign a new role to a user *(MANAGER)* |

</details>

<details>
<summary><b>🚗 Cars</b> — <code>/cars</code> (open to read · <code>MANAGER</code> to write)</summary>

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/cars` | Paginated list of all cars in the fleet |
| `GET` | `/cars/{id}` | Fetch detailed info about a single car |
| `POST` | `/cars` | Add a new car *(MANAGER)* |
| `PATCH` | `/cars/{id}` | Update a car, including inventory *(MANAGER)* |
| `DELETE` | `/cars/{id}` | Soft-delete a car *(MANAGER)* |

</details>

<details>
<summary><b>🧾 Rentals</b> — <code>/rentals</code> (<code>CUSTOMER</code> for own rentals · <code>MANAGER</code> for any)</summary>

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/rentals` | Start a rental — reserves a car and decrements its inventory |
| `GET` | `/rentals?user_id=...&is_active=...` | List rentals, filterable by user (managers only) and active status |
| `GET` | `/rentals/{id}` | Fetch a single rental in detail |
| `POST` | `/rentals/{id}/return` | Return a rental — sets the actual return date and frees the car up |

</details>

<details>
<summary><b>💳 Payments</b> — <code>/payments</code> (<code>CUSTOMER</code> for own payments · <code>MANAGER</code> for any)</summary>

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/payments?user_id=...` | List payments — own only for customers, filterable by user for managers |
| `POST` | `/payments` | Create a Stripe checkout session for a rental (`PAYMENT` or `FINE`) |
| `GET` | `/payments/success/{sessionId}` | Stripe redirect after a successful payment (public) |
| `GET` | `/payments/cancel/{sessionId}` | Stripe redirect after a cancelled payment (public) |

</details>

## 🚀 Getting Started

### Prerequisites

- Java 17+
- Maven (or use the bundled `./mvnw` wrapper)
- Docker & Docker Compose (recommended — spins up MySQL for you)
- A [Stripe](https://dashboard.stripe.com/test/apikeys) test secret key
- A [Telegram bot token](https://core.telegram.org/bots#how-do-i-create-a-bot) and the chat id to notify

### 1. Clone the repository

```bash
git clone https://github.com/Constantin-Haranskiy/car-sharing-service.git
cd car-sharing-service
```

### 2. Configure environment variables

Copy the template and fill in your own values:

```bash
cp .env.template .env
```

```dotenv
# .env
MYSQLDB_USER=root
MYSQLDB_PASSWORD=your_db_password
MYSQLDB_ROOT_PASSWORD=your_root_password
MYSQLDB_DATABASE=car_sharing
MYSQLDB_LOCAL_PORT=3306
MYSQLDB_DOCKER_PORT=3306

SPRING_LOCAL_PORT=8080
SPRING_DOCKER_PORT=8080
DEBUG_PORT=5005

JWT_EXPIRATION=3600000
JWT_SECRET=replace_with_a_long_random_secret

FINE_MULTIPLIER=1.5
TELEGRAM_CHAT_ID=your_telegram_chat_id
TELEGRAM_BOT_TOKEN=your_telegram_bot_token
NOTIFICATION_TIMER_CRON=0 0 9 * * *
STRIPE_API_KEY=sk_test_your_stripe_secret_key
```

### 3. Run it — pick one

**Option A: Docker Compose (recommended)**

Builds the app image and starts it alongside a MySQL container, wired together automatically:

```bash
docker compose up --build
```

The API is now live at `http://localhost:${SPRING_LOCAL_PORT}` and a remote debugger can attach on `${DEBUG_PORT}`.

**Option B: Local MySQL + Maven**

If you already have MySQL running locally, export the variables from `.env` into your shell and run:

```bash
./mvnw spring-boot:run
```

Liquibase applies all schema migrations automatically on startup — no manual SQL required, and a default manager
account is seeded for you (see the Liquibase changelog under `src/main/resources/db/changelog/change/`).

### 4. Try it out

1. Open Swagger UI: `http://localhost:8080/swagger-ui/index.html`
2. `POST /auth/register` to create a customer account (or `/auth/login` with the seeded default manager).
3. Copy the returned JWT and click **Authorize** in Swagger UI (`Bearer <token>`).
4. Browse `/cars`, `POST /rentals` to reserve one, then `POST /rentals/{id}/return` when you're done.
5. `POST /payments` to open a Stripe checkout session and pay in test mode.

## ✅ Testing

```bash
./mvnw verify
```

- **Unit tests** (`service`, mocked repositories via Mockito) verify business logic in isolation — inventory checks,
  fine calculation, role-based filtering.
- **Integration tests** (`controller`, `repository`) spin up a real, disposable **MySQL container via
  Testcontainers**, so what's tested is the actual SQL behavior — not an H2 approximation of it.
- Checkstyle runs as part of the Maven `compile` phase, so style violations fail the build *before* tests even run —
  the same gate enforced in CI (see `.github/workflows/ci.yml`).

---

No license has been specified for this project yet.
