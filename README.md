# **BandSpace - Musician Booking & Studio Management System**

### **Developer:** John Andrew Cauban
### **Current Status:** **Phase 1 (User Registration & Login) - COMPLETED**

---

## **1. Project Concept & Flow**
**BandSpace** is designed to bridge the gap between musicians and recording studios. This first phase established the **Security Foundation** of the system.

### **The Authentication Flow**:
* **Registration:** New users provide their **Name**, **Email**, and **Password** through the React frontend.
* **Security:** The backend receives the request and **hashes the password** using the **BCrypt** algorithm before saving it to the database.
* **Persistence:** User data is stored in a relational table named **USERS**.
* **Login:** The system validates credentials by comparing the raw login input against the stored hash in the database.

---

## **2. Project Folder Illustration**
IT342-Cauban-BandSpace/
├── .git/                        # Local Git repository configuration
├── backend/                     # Logic Tier (Spring Boot / Maven)
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── edu/cit/cauban/bandspace/
│   │   │   │       ├── controller/   # REST API Endpoints (Auth)
│   │   │   │       ├── model/        # User Entity
│   │   │   │       └── repository/   # Database queries (JPA)
│   │   │   └── resources/
│   │   │       └── application.properties # H2/Database settings
│   └── pom.xml                  # Maven dependencies
├── web/                         # Presentation Tier (React + TypeScript)
│   ├── node_modules/            # (Ignored in Git) Installed libraries
│   ├── public/                  # Static assets
│   ├── src/
│   │   ├── api/                 # Axios configuration (axios.ts)
│   │   ├── pages/               # UI Screens (Login.tsx, Register.tsx)
│   │   ├── App.tsx              # Main Navigator/Routes
│   │   ├── index.css            # Tailwind CSS directives
│   │   └── main.tsx             # React Entry point
│   ├── package.json             # Frontend dependencies
│   ├── tailwind.config.js       # CSS configuration
│   └── tsconfig.json            # TypeScript rules
├── docs/                        # Project Documentation & Lab Reports
├── mobile/                      # (Reserved for future development)
└── TASKLIST.md                  # Development roadmap and status


## **3. Technical Stack & Dependencies**

### **Frontend (Presentation Tier)**:
* **Framework:** **React 18** (Classic Template)
* **Language:** **TypeScript (.tsx)** for strict type safety
* **API Client:** **Axios** for backend communication
* **Routing:** **React Router Dom** for navigation between Login and Register pages
* **Types:** `@types/axios` and `@types/react-router-dom` installed for development support

### **Backend (Logic Tier)**:
* **Framework:** **Spring Boot 3.5.x**
* **Build Tool:** **Maven**
* **Security:** **Spring Security** with **BCrypt** hashing for one-way password protection
* **Database:** **H2 (In-Memory)** for testing; migrating to **Supabase** for persistence

---

## **4. Database Schema**
**Table Name:** `USERS`
* `ID`: *Primary Key (BIGINT)*
* `NAME`: *User's full name (VARCHAR)*
* `EMAIL`: *Unique registration email (VARCHAR)*
* `PASSWORD`: *BCrypt-hashed string (VARCHAR)*
* `ROLE`: *User permissions (Default: ROLE_USER)*
* `CREATED_AT`: *Record timestamp*

---

## **5. Critical Setup Instructions**

### **PowerShell Script Bypass**:
Due to lab environment restrictions, you **must** run this command in the VS Code terminal before executing `npm` commands:
* `Set-ExecutionPolicy -ExecutionPolicy Bypass -Scope Process`

### **Running the Application**:
1.  **Backend:** Launch the Spring Boot application via IntelliJ.
2.  **Database:** Access the H2 Console at `http://localhost:8080/h2-console`.
    * **JDBC URL:** `jdbc:h2:mem:bandspace_db`
    * **User:** `sa`
3.  **Frontend:** Navigate to the `/web` folder and run `npm start`.
    * **Local Host:** `http://localhost:3000`
