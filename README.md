# 🎟️ TicketHub — High-Concurrency Event Booking API

> A backend system designed to handle high-traffic event seat reservations with data integrity, concurrency control, and clean architecture — built as a real-world laboratory for distributed systems patterns.

[![Java](https://img.shields.io/badge/Java_25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)]()
[![Spring Boot](https://img.shields.io/badge/Spring_Boot_4-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)]()
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)]()
[![MongoDB](https://img.shields.io/badge/MongoDB-47A248?style=for-the-badge&logo=mongodb&logoColor=white)]()
[![RabbitMQ](https://img.shields.io/badge/RabbitMQ-FF6600?style=for-the-badge&logo=rabbitmq&logoColor=white)]()
[![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)]()

---

## 📌 Table of Contents

- [Overview](#-overview)
- [Tech Stack](#️-tech-stack)
- [Architecture](#️-architecture)
  - [Current Flow](#current-flow)
  - [Planned Flow](#planned-flow-with-users--events)
- [CQRS & Polyglot Persistence](#-cqrs--polyglot-persistence)
- [Booking Expiration Flow](#-booking-expiration-flow-ttldlq)
- [Key Features & Roadmap](#-key-features--roadmap)
- [Project Structure](#-project-structure)
- [Getting Started](#-getting-started)
- [Author](#-author)

---

## 🧭 Overview

TicketHub tackles one of the most classic distributed systems challenges: **how do you sell 1000 tickets to 10,000 concurrent users without double-booking a single seat?**

The system is built around three core concerns:

- **Data Integrity** — database-level constraints and transactional locks prevent race conditions
- **Decoupled Scalability** — CQRS with polyglot persistence (PostgreSQL for writes, MongoDB for reads)
- **Automatic Expiration** — unpaid reservations expire via RabbitMQ TTL + Dead Letter Queue, freeing seats without polling

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 25 (Records, Pattern Matching, Sealed Classes) |
| Framework | Spring Boot 4 |
| Write Database | PostgreSQL (ACID, relational integrity) |
| Read Database | MongoDB (optimized queries, flexible schema) |
| Messaging | RabbitMQ + Spring AMQP |
| Migrations | Flyway |
| Mapping | MapStruct |
| Testing | JUnit 5 + Mockito |
| Docs | SpringDoc OpenAPI (Swagger UI) |
| Infrastructure | Docker + Docker Compose |

---

## 🏗️ Architecture

### Current Flow

The current implementation covers the full booking lifecycle with CQRS, polyglot persistence, and automatic seat expiration via TTL/DLQ.

```mermaid
flowchart TD
    Client(["🖥️ Client (REST)"])

    subgraph API ["API Layer"]
        BC["BookingController"]
        EC["EventController"]
    end

    subgraph APP ["Application Layer"]
        CMD["Command Handlers\n(Create / Cancel / Confirm)"]
        QRY["Query Handlers\n(Find Bookings / Seats)"]
    end

    subgraph DOMAIN ["Domain Layer"]
        BK["Booking Aggregate\nPENDING → CONFIRMED → EXPIRED"]
        EV["Event Aggregate"]
        ST["Seat Value Object"]
    end

    subgraph WRITE ["Write Side"]
        PG[("PostgreSQL\n(Source of Truth)")]
        FLY["Flyway Migrations"]
    end

    subgraph MESSAGING ["Messaging — RabbitMQ"]
        TTL["booking.expiration.queue\n(TTL configured via Spring AMQP)"]
        DLQ["booking.expiration.dlq\n(Dead Letter Queue)"]
        SYNC["sync.exchange\n(DB Sync Events)"]
    end

    subgraph READ ["Read Side"]
        MDB[("MongoDB\n(Query Optimized)")]
    end

    Client --> BC & EC
    BC --> CMD
    EC --> QRY
    CMD --> DOMAIN
    DOMAIN --> PG
    FLY -.-> PG
    CMD --> TTL
    TTL -- "TTL expires (unpaid)" --> DLQ
    DLQ --> CMD
    CMD -- "booking.created/updated/deleted" --> SYNC
    SYNC --> MDB
    QRY --> MDB
```

---

### Planned Flow (with Users & Events)

The next milestone introduces user authentication, event management by organizers, and a notification layer.

```mermaid
flowchart TD
    USER(["👤 User"])
    ORG(["🏢 Organizer"])

    subgraph AUTH ["Auth Service (Planned)"]
        JWT["JWT / OAuth2"]
    end

    subgraph EVENT_MGMT ["Event Management (Planned)"]
        EVC["EventController"]
        EVS["EventService"]
        EVR[("Event Store\nPostgreSQL")]
    end

    subgraph BOOKING ["Booking Service (Current)"]
        BC["BookingController"]
        CMD["Command Handlers"]
        QRY["Query Handlers"]
        PG[("PostgreSQL")]
        MDB[("MongoDB")]
    end

    subgraph MESSAGING ["RabbitMQ"]
        TTL["Expiration Queue (TTL)"]
        DLQ["Dead Letter Queue"]
        SYNC["DB Sync Exchange"]
        NOTIFY["notification.exchange\n(Planned)"]
    end

    subgraph NOTIFY_SVC ["Notification Service (Planned)"]
        EMAIL["Email / Push"]
    end

    USER -- "Register / Login" --> JWT
    ORG -- "Create / Manage Events" --> EVC
    EVC --> EVS --> EVR
    EVR -- "event.created" --> SYNC

    USER -- "Book Seat" --> BC
    BC --> CMD --> PG
    CMD --> TTL
    TTL -- "expires" --> DLQ --> CMD
    CMD --> SYNC --> MDB
    QRY --> MDB

    CMD --> NOTIFY --> EMAIL
    USER -- "Read Availability" --> QRY
```

---

## 🔄 CQRS & Polyglot Persistence

TicketHub separates read and write responsibilities into independent paths backed by different databases.

```mermaid
flowchart LR
    subgraph WRITE ["✍️ Write Side"]
        direction TB
        W1["HTTP POST/PUT/DELETE"] --> W2["Command Handler"]
        W2 --> W3[("PostgreSQL\nSource of Truth")]
        W2 --> W4["RabbitMQ\nsync.exchange"]
    end

    subgraph READ ["📖 Read Side"]
        direction TB
        R1["HTTP GET"] --> R2["Query Handler"]
        R2 --> R3[("MongoDB\nRead Optimized")]
    end

    W4 -- "booking.created\nbooking.updated\nbooking.deleted" --> R3
```

**Why polyglot persistence?**

- **PostgreSQL** guarantees ACID transactions and prevents double-booking with database-level constraints
- **MongoDB** serves read queries with flexible document structure, optimized for seat availability maps
- Both stay in sync via asynchronous events through RabbitMQ — no direct coupling between sides

---

## ⏱️ Booking Expiration Flow (TTL/DLQ)

```mermaid
sequenceDiagram
    actor User
    participant API
    participant RabbitMQ
    participant DLQ
    participant Handler
    participant PostgreSQL

    User->>API: POST /bookings
    API->>PostgreSQL: Save booking (PENDING)
    API->>RabbitMQ: Publish to expiration.queue (TTL set)

    Note over RabbitMQ: Seat held for X minutes

    alt User confirms payment
        User->>API: POST /bookings/{id}/confirm
        API->>PostgreSQL: Update status → CONFIRMED
    else TTL expires (no payment)
        RabbitMQ-->>DLQ: Message dead-lettered
        DLQ->>Handler: ExpirationConsumer triggered
        Handler->>PostgreSQL: Update status → EXPIRED
        Note over PostgreSQL: Seat released for next user
    end
```

**Why Spring AMQP instead of Spring Cloud Stream?**

Spring Cloud Stream abstracts messaging configuration and does not expose per-message TTL natively. To set expiration at the message level, the `RabbitExpirationConfig` class configures the queue directly via Spring AMQP — giving full control over TTL and DLQ binding without workarounds.

---

## ✅ Key Features & Roadmap

### Implemented
- [x] Booking lifecycle — `PENDING → CONFIRMED → EXPIRED`
- [x] CQRS with polyglot persistence (PostgreSQL + MongoDB)
- [x] DB sync via RabbitMQ — Create, Update, Delete events
- [x] Automatic seat expiration — TTL + Dead Letter Queue
- [x] Database schema versioning with Flyway
- [x] Domain logic covered with JUnit 5 + Mockito
- [x] API documentation via Swagger UI
- [x] POM organized by concern — `web`, `databases`, `migration`, `messaging`, `docs`, `tests`, `utilities`

### Planned
- [ ] User authentication — JWT / OAuth2
- [ ] Organizer role — event creation and management
- [ ] Notification service — email / push on booking status changes
- [ ] Read-optimized seat availability map (MongoDB query side)
- [ ] Kubernetes deployment manifests

---

## 📁 Project Structure

```
src/
└── main/
    └── java/
        └── com.tickethub/
            ├── api/              # Controllers, DTOs, exception handlers
            ├── application/      # Command & Query handlers, use cases
            ├── domain/           # Aggregates, value objects, domain events
            └── infrastructure/   # Repositories, messaging, config
                ├── persistence/  # PostgreSQL + MongoDB adapters
                ├── messaging/    # RabbitMQ producers & consumers
                │   └── config/   # RabbitExpirationConfig (TTL/DLQ)
                └── migration/    # Flyway scripts
```

---

## 🚀 Getting Started

**Prerequisites:** Java 25, Docker

```bash
# Clone the repository
git clone https://github.com/bernardommecabo/ticket-hub.git
cd ticket-hub

# Start infrastructure (PostgreSQL, MongoDB, RabbitMQ)
docker-compose up -d

# Run the application
./mvnw spring-boot:run
```

API docs available at: `http://localhost:8080/swagger-ui.html`

---

## 👨‍💻 Author

**Bernardo Guilherme Madruga Mecabô**

[![LinkedIn](https://img.shields.io/badge/LinkedIn-0077B5?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/bernardomecabo/)
[![GitHub](https://img.shields.io/badge/GitHub-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/bernardommecabo)