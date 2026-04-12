# **BandSpace - Musician Booking & Studio Management System**

### **Developer:** John Andrew Cauban
### **Current Status:** **Phase 2 (Design Pattern Refactoring) - COMPLETED**

---

## **1. Project Concept & Flow**
**BandSpace** is designed to bridge the gap between musicians and recording studios. Following the establishment of the **Security Foundation**, this phase integrated professional design patterns to improve system maintainability.

### **The Technical Flow**:
* **Registration:** New users provide details through the React frontend.
* **Security:** The backend hashes passwords using the **BCrypt** algorithm (12 salt rounds) before saving them to the database.
* **Global Rules:** A **Singleton Pattern** via the `SystemSettingsManager` centralizes application-wide constants, such as band name character limits, ensuring a single source of truth for system configurations.
* **Persistence:** User data is stored in a relational table named **USERS**.
* **Login:** The system validates credentials by comparing raw input against the stored BCrypt hash.

---

## **2. Project Folder Illustration**
IT342-Cauban-BandSpace/
├── **backend/** (Spring Boot / Maven Source)
│   └── src/main/java/edu/cit/cauban/bandspace/
│       ├── **config/** (Security & Singleton Configuration)
│       ├── **controller/** (REST Auth Endpoints)
│       ├── **service/** (Refactored Business Logic)
│       └── **model/** (JPA Entities)
├── **web/** (React / TypeScript Frontend)
├── **docs/** (Phase Reports & Design Pattern Research)
├── **mobile/** (Future Android/iOS expansion)
└── **TASKLIST.md** (Progress tracking)


## **3. Technical Stack & Architecture**

### **Applied Design Patterns**:
* **Singleton Pattern (Creational):** Implemented in `SystemSettingsManager` to manage global settings and resource efficiency.

### **Frontend (Presentation Tier)**:
* **Framework:** **React 18** (Classic Template)
* **Language:** **TypeScript (.tsx)** for strict type safety
* **API Client:** **Axios** for backend communication
* **Routing:** **React Router Dom** for navigation

### **Backend (Logic Tier)**:
* **Framework:** **Spring Boot 3.x**
* **Security:** **Spring Security** with **BCrypt** hashing
* **Database:** **H2 (In-Memory)** for development; transitioning to **Supabase**

---

## **4. Database Schema**
**Table Name:** `USERS`
* `ID`: *Primary Key (BIGINT)*
* `FIRST_NAME`: *User's given name (VARCHAR)*
* `LAST_NAME`: *User's family name (VARCHAR)*
* `BAND_NAME`: *Optional band association (VARCHAR)*
* `EMAIL`: *Unique registration email (VARCHAR)*
* `PASSWORD`: *BCrypt-hashed string (VARCHAR)*
* `ROLE`: *User permissions (Default: ROLE_USER)*
* `CREATED_AT`: *Record timestamp*

---

## **5. Critical Setup Instructions**

### **PowerShell Script Bypass**:
Due to lab environment restrictions, run this in the VS Code terminal before executing `npm` or `git` commands:
* `Set-ExecutionPolicy -ExecutionPolicy Bypass -Scope Process`

### **Running the Application**:
1.  **Backend:** Launch via `BandspaceApplication.java` in your IDE.
2.  **Database:** Access H2 Console at `http://localhost:8080/h2-console`.
    * **JDBC URL:** `jdbc:h2:mem:bandspace_db`
    * **User:** `sa`
3.  **Frontend:** Navigate to `/web` and run `npm start`.
    * **Local Host:** `http://localhost:3000`

---

## **6. Version Control**
The design pattern refactoring work is isolated in the following branch:
* **Branch:** `feature/design-patterns-refactor`