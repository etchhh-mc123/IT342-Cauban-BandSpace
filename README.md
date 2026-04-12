# **BandSpace - Musician Booking & Studio Management System**

### **Developer:** John Andrew Cauban
### **Current Status:** **Phase 3 (Development & Implementation) - 95% COMPLETED**

---

## **1. Project Concept & Flow**
**BandSpace** is designed to bridge the gap between musicians and recording studios. Following the **Design Pattern Refactoring**, this phase focused on full-stack implementation, cloud persistence, and the core booking transaction loop.

### **The Technical Flow**:
* **Registration:** New users provide details through the React frontend.
* **Supabase Integration:** User data and booking records are now persisted in **Supabase (PostgreSQL)** for reliable cloud storage.
* **Personalization:** Implemented a **Base64** pipeline to store profile pictures directly in the database as `TEXT`.
* **Booking System:** A real-time reservation system that validates room availability and records bookings with a "Confirmed" status.
* **Login:** The system validates credentials using **BCrypt** and establishes a persistent session reflected in a reactive **Navbar Capsule**.

---

## **2. Project Folder Illustration**
IT342-Cauban-BandSpace/
├── **backend/** (Spring Boot / Maven Source)
│   └── src/main/java/edu/cit/cauban/bandspace/
│       ├── **config/** (Security & CORS Configuration)
│       ├── **controller/** (Auth & Booking Endpoints)
│       ├── **service/** (Business Logic & Concurrency Control)
│       └── **model/** (JPA Entities for Users/Rooms/Bookings)
├── **web/** (React / TypeScript Frontend)
│   └── src/api/ (Axios API Client definitions)
├── **docs/** (Phase Reports & Implementation Docs)
├── **mobile/** (Future Android/iOS expansion)
└── **TASKLIST.md** (Progress tracking)


## **3. Technical Stack & Architecture**

### **Applied Design Patterns**:
* **Singleton Pattern:** Managed via `SystemSettingsManager` for global application constants.

### **Frontend (Presentation Tier)**:
* **Framework:** **React 18** utilizing **TypeScript (.tsx)** for strict type safety.
* **State Management:** `localStorage` synchronized with a dynamic **Navbar** for session persistence.

### **Backend (Logic Tier)**:
* **Framework:** **Spring Boot 3.x**.
* **Security:** **Spring Security** with **BCrypt** hashing.
* **Database:** **Supabase (PostgreSQL)**.

---

## **4. Database Schema**

**Table: `USERS`**
* `ID`: *Primary Key (BIGINT)*
* `FIRST_NAME`: *User's given name (VARCHAR)*
* `LAST_NAME`: *User's family name (VARCHAR)*
* `BAND_NAME`: *Artist group association (VARCHAR)*
* `PROFILE_PICTURE`: *Base64 encoded string (**TEXT**)*
* `EMAIL`: *Unique registration email (VARCHAR)*
* `PASSWORD`: *BCrypt-hashed string (VARCHAR)*

**Table: `BOOKINGS`**
* `ID`: *Primary Key (BIGINT)*
* `USER_ID`: *Foreign Key (Link to USERS)*
* `ROOM_ID`: *Foreign Key (Link to ROOMS)*
* `BOOKING_DATE`: *Date of session*
* `START_TIME`: *LocalTime of session*
* `STATUS`: *Reservation state (e.g., CONFIRMED)*

---

## **5. Critical Setup Instructions**

### **PowerShell Script Bypass**:
Due to lab environment restrictions, run this in the VS Code terminal before executing `npm` or `git` commands:
* `Set-ExecutionPolicy -ExecutionPolicy Bypass -Scope Process`

### **Running the Application**:
1.  **Backend:** Launch via `BandspaceApplication.java` in IntelliJ IDEA.
2.  **Frontend:** Navigate to `/web` in VS Code and run `npm start`.
    * **Local Host:** `http://localhost:3000`

---

## **6. Version Control**
The development and implementation work for Phase 3 is isolated in the following branch:
* **Branch:** `phase3-web-booking`