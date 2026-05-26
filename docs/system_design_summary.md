# BandSpace: System Design Document (SDD) Summary & Implementation Roadmap

Welcome to the comprehensive, interactive summary of the **BandSpace (Music Room & Rehearsal Studio Booking System)**. This document synthesizes all 15 pages of the SDD prepared for **IT342: System Integration and Architecture** at Cebu Institute of Technology - University.

It serves as a developer-friendly reference guide, featuring enhanced visual architectural diagrams, complete relational schemas, exact API contracts, and an aligned implementation schedule.

---

## 1. Executive Summary & Project Scope

**BandSpace** is a centralized reservation platform designed to bridge the gap between musicians looking for rehearsal spaces and studio administrators managing room inventory and schedules. By offering real-time availability checking and instant digital bookings, it eliminates the need for in-person studio visits and prevents double-booking conflicts.

### Scope Matrix

| Category | Included Features (In MVP Scope) | Excluded Features (Out of Scope) |
| :--- | :--- | :--- |
| **User Access** | • Email/password registration & login<br>• JWT authentication state management | • Social media single sign-on (SSO)<br>• Multi-factor authentication (MFA) |
| **Room Directory** | • Room catalog grid layout<br>• Equipment details & search by equipment | • Customer review & rating system |
| **Reservations** | • View real-time slot availability<br>• Book 1-hour or 2-hour slots<br>• Cancel reservations | • Direct online payment gateway integration (uses **Cash on site** instead) |
| **Dashboards** | • Customer panel: view history & upcoming slots<br>• Admin panel: CRUD operations for rooms, master schedule view | • Advanced analytics dashboards & reporting<br>• Email or SMS notification systems |

---

## 2. System Architecture

BandSpace adopts a robust **three-tier architecture** with dedicated clients, a centralized API, and a relational database backend.

### Component Diagram
```mermaid
graph TD
    subgraph Clients["1. Frontend Presentation Layer"]
        Web["Web Client <br> (React 18 + TS + Tailwind CSS)"]
        Mobile["Mobile Client <br> (Android 7.0+ + Kotlin + Jetpack Compose)"]
    end

    subgraph API["2. Backend Application Layer"]
        SpringBoot["Spring Boot 3.x REST API"]
        SpringSecurity["Spring Security <br> (JWT Authentication & Role-based Guards)"]
        JPA["Spring Data JPA / Hibernate"]
        
        SpringBoot --- SpringSecurity
        SpringBoot --- JPA
    end

    subgraph Database["3. Data Persistence Layer"]
        Postgres[(PostgreSQL 14+ Relational DB)]
    end

    Web -->|HTTP / REST API + JWT| SpringBoot
    Mobile -->|HTTP / REST API + JWT| SpringBoot
    JPA -->|PostgreSQL Dialect / SQL| Postgres

    style Clients fill:#f9f9f9,stroke:#333,stroke-width:2px
    style API fill:#e8f4f8,stroke:#0277bd,stroke-width:2px
    style Database fill:#efebe9,stroke:#4e342e,stroke-width:2px
```

---

## 3. Database Design & Relational Schema

The persistence layer relies on a clear relational structure modeling users, rooms, and transactional reservation data.

### Entity Relationship Diagram (ERD)
```mermaid
erDiagram
    users {
        bigint id PK "Auto-Increment"
        string email UK "Not Null"
        string password_hash "Not Null"
        string full_name "Not Null"
        string role "DEFAULT 'ROLE_USER'"
        timestamp created_at "DEFAULT CURRENT_TIMESTAMP"
    }

    rooms {
        bigint id PK "Auto-Increment"
        string name "Not Null"
        text description
        text equipment_list "Comma-separated or JSON list"
        integer capacity "Not Null"
        decimal price_per_hour "Not Null"
    }

    bookings {
        bigint id PK "Auto-Increment"
        bigint user_id FK "References users.id"
        bigint room_id FK "References rooms.id"
        date date "Not Null"
        time start_time "Not Null"
        integer duration "1 or 2 hours"
        string status "DEFAULT 'CONFIRMED'"
    }

    users ||--o{ bookings : "places"
    rooms ||--o{ bookings : "holds"
```

### Table Details & Attributes

#### 1. `users`
*Stores user identity, credentials, and role authorizations.*
* **`id`** (bigint, PK): Unique identification key.
* **`email`** (varchar, Unique): Registration email address (used as username).
* **`password_hash`** (varchar): Salted bcrypt-hashed credential (12 salt rounds).
* **`full_name`** (varchar): User's legal or screen name.
* **`role`** (varchar): Controls authorization (`ROLE_USER` or `ROLE_ADMIN`).
* **`created_at`** (timestamp): Account creation timestamp.

#### 2. `rooms`
*Contains rehearsal room profiles and capabilities.*
* **`id`** (bigint, PK): Unique room identification key.
* **`name`** (varchar): Rehearsal room name (e.g., "Studio A", "Band Room").
* **`description`** (text): Narrative describing room acoustics, rules, or design.
* **`equipment_list`** (text): List of instruments, amplifiers, and setups available in the room.
* **`capacity`** (integer): Maximum occupiable headcount.
* **`price_per_hour`** (numeric/decimal): Hourly booking rate in PHP.

#### 3. `bookings`
*Holds time-slot transactions and tracks occupancy.*
* **`id`** (bigint, PK): Unique reservation transactional key.
* **`user_id`** (bigint, FK): Links back to the user who placed the booking.
* **`room_id`** (bigint, FK): Links to the booked studio/room.
* **`date`** (date): Specific booking date (YYYY-MM-DD).
* **`start_time`** (time): Clock hour start time.
* **`duration`** (integer): Duration of booking (typically `1` or `2` hours).
* **`status`** (varchar): Status flag (`CONFIRMED`, `CANCELLED`, `MAINTENANCE`).

---

## 4. API Endpoints & Contracts

Communication between frontend and backend is handled via standard JSON REST endpoints protected by JWT bearer tokens in the authorization headers.

| Feature Area | Method | Endpoint | Description | Request Body Payload | Response Payload |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Authentication** | `POST` | `/auth/register` | Creates a new user profile | `{"email": "...", "password": "...", "fullName": "...", "groupName": "..."}` | `{"message": "Registration successful"}` |
| **Authentication** | `POST` | `/auth/login` | Authenticates user & issues JWT token | `{"email": "...", "password": "..."}` | `{"token": "JWT_TOKEN_STRING", "role": "ROLE_USER"}` |
| **Rooms** | `GET` | `/rooms` | Fetches a catalog of all rooms | None | `[{"id": 1, "name": "Studio A", "pricePerHour": 350.00, ...}]` |
| **Rooms** | `GET` | `/rooms/{id}` | Fetches equipment lists and room details | None | `{"id": 1, "name": "Studio A", "equipmentList": "Drum kit, Marshall amp..."}` |
| **Rooms (Admin)** | `POST` | `/rooms` | Adds a new room to inventory | `{"name": "...", "capacity": 6, "price": 400.00}` | `{"id": 3, "name": "...", "status": "ACTIVE"}` |
| **Rooms (Admin)** | `PUT` | `/rooms/{id}` | Modifies existing room parameters | `{"name": "Updated", "capacity": 8}` | `{"id": 3, "status": "UPDATED"}` |
| **Rooms (Admin)** | `DELETE`| `/rooms/{id}` | Deletes a room from database | None | `{"message": "Room deleted successfully"}` |
| **Bookings** | `POST` | `/bookings` | Places reservation on a slot | `{"roomId": 1, "date": "2026-05-25", "startTime": "14:00:00", "duration": 2}` | `{"bookingId": 45, "status": "CONFIRMED", "timeSlot": "14:00 - 16:00"}` |
| **Bookings** | `GET` | `/bookings` | Retrieves authenticated user's history | None | `[{"bookingId": 45, "roomName": "Studio A", "date": "..."}]` |
| **Bookings** | `DELETE`| `/bookings/{id}` | Cancels an upcoming booking | None | `{"message": "Booking cancelled successfully"}` |

### Error Codes & Behavior

* **`401 Unauthorized`**: Occurs if a token is expired, invalid, or missing when attempting booking/admin functions.
* **`404 Not Found`**: Occurs if retrieving or updating a non-existent `roomId` or `bookingId`.
* **`409 Conflict`**: Occurs if attempting to book a slot that overlaps with an existing active booking ("Slot already booked").

---

## 5. Non-Functional Requirements (NFR)

To satisfy the academic parameters set by **Sir Fred**, the application must adhere to strict quality-of-service parameters:

* **Performance & Scalability**:
  * API response duration must be $\le 2$ seconds for availability lookups.
  * System must handle **50+ concurrent users** smoothly without database contention.
  * Relational database indexes must keep read query completion $\le 500$ ms.
* **Security Constraints**:
  * **HTTPS** must secure all data in transit across deployed endpoints.
  * Admin controller routing guarded behind strict `@PreAuthorize("hasRole('ROLE_ADMIN')")` filters.
  * Strong hashing utilizing `bcrypt` (12 rounds) to protect credentials at rest.
* **Usability Requirements**:
  * Mobile buttons must offer touch-targets of **at least 44x44px** to prevent accidental input ("fat-finger friendly").
  * Low-light styling accommodations for reading schedules within dimly lit recording studios.
  * Instant, human-readable feedback messages (e.g., *"Sorry, this slot is taken"* instead of dry stack trace dumps).

---

## 6. Implementation Timeline & Critical Path

```
WEEK 1-2      Planning, Requirements, DB & Wireframe Design (Done)
WEEK 3-4      Backend Development: Entities, Authentication, Booking Logic
WEEK 5-6      Web Client: Component Library Setup, Booking Interface, Admin Dashboard
WEEK 7-8      Mobile Client: Retrofit Setup, Mobile Flow UI Polish
WEEK 9-10     Integration Testing, Regression QA, Railway/Vercel Deployment
```

### Critical Path Elements

1. **Authentication Engine (Week 3)**: Secure user identities and security contexts must exist before bookings can be linked.
2. **Room catalog & Database Seed (Week 3-4)**: Relational inventory controls must exist before schedules can be populated.
3. **Double-Booking Prevention Logic (Week 4)**: The core transaction logic. Requires atomic locking or query-level validation to prevent race conditions.
4. **Schedule Visualizer (Week 6)**: Providing calendar interface feedback.
5. **Cross-Platform Synchronization (Week 9)**: Synchronous REST responses ensure the Android app and Web app immediately reflect modifications made in each client.
