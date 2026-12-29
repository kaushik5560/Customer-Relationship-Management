# PulseCRM — Full-Stack Customer Relationship Management System

**Month 4 Project** built with **Spring Boot + Spring Security + JWT + MySQL + Swagger/OpenAPI** on the backend and **React.js + Vite + React Router + Axios + Recharts** on the frontend.

---

## Project Structure

```text
Customer Relationship Management/
├── crm-backend/                  # Java Spring Boot REST API (Port 8080)
│   ├── src/main/java/com/skybrisk/crm/
│   │   ├── config/               # OpenAPI (Swagger) config & sample DataSeeder
│   │   ├── controller/           # Auth, User, Customer, Lead, Task, Sale, Dashboard
│   │   ├── dto/                  # Request/Response DTOs & PageResponse
│   │   ├── exception/            # Custom exceptions & GlobalExceptionHandler
│   │   ├── model/                # JPA entities & enums
│   │   ├── repository/           # Spring Data JPA repositories with filters & pagination
│   │   ├── security/             # JWT service, filter, UserDetailsService, SecurityConfig
│   │   └── service/              # Business logic with RBAC
│   ├── src/main/resources/application.properties
│   ├── src/test/java/com/skybrisk/crm/service/   # JUnit 5 + Mockito unit tests
│   └── pom.xml
├── crm-frontend/                 # React.js (Vite) Frontend (Port 5173)
│   └── src/
│       ├── components/           # Layout, ProtectedRoute, Modal, Pagination, StatusBadge, ConfirmDialog
│       ├── context/              # AuthContext, ThemeContext (Dark Mode), ToastContext
│       ├── pages/                # Login, Register, Dashboard, Customers, Leads, Tasks, Sales
│       ├── services/             # Axios API client & module services
│       ├── utils/                # Constants, formatters, CSV report export
│       └── App.jsx
├── database/
│   └── schema.sql                # Standalone MySQL DDL script
└── postman/
    └── CRM_Software_API.postman_collection.json
```

---

## Quick Start

### 1. MySQL Setup
Ensure **MySQL Server 8.x** is running on `localhost:3306`.
- Either run `database/schema.sql` manually, **or** let Spring Boot auto-create `crm_db` and tables (`createDatabaseIfNotExist=true` + `ddl-auto=update`).
- Update credentials in `crm-backend/src/main/resources/application.properties` or pass environment variables: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.

### 2. Run Backend (Spring Boot)
```powershell
cd crm-backend
mvn spring-boot:run
```
(If `mvn` is not on PATH, open `crm-backend` in IntelliJ IDEA / Eclipse / VS Code or run the Maven binary installed under `%USERPROFILE%\.m2\wrapper\dists`.)

- **API Base URL:** `http://localhost:8080/api`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

### 3. Run Frontend (React.js)
```powershell
cd crm-frontend
npm install
npm run dev
```
Open `http://localhost:5173` in your browser.

### 4. Demo Accounts (Auto-Seeded when DB is empty)
| Role | Email | Password |
| :--- | :--- | :--- |
| **Admin** | `admin@crm.com` | `admin123` |
| **Sales Rep** | `sales@crm.com` | `sales123` |
| **Sales Rep** | `rohan@crm.com` | `sales123` |

---

## API Endpoints Checklist

- **Auth & Users:**
  - `POST /api/register` — Register new user (`ADMIN` or `SALES`)
  - `POST /api/login` — Login, return JWT token
  - `GET /api/users/me` — Logged-in user profile
  - `GET /api/users` — List users (Admin only, for assignments)
- **Customers (`/api/customers`):** `GET` (paginated + search), `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}` (Admin only)
- **Leads (`/api/leads`):** `GET` (paginated + status/source/search filters), `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}` (Admin only)
- **Tasks (`/api/tasks`):** `GET` (paginated + `mineOnly`/status/priority filters), `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}`
- **Sales (`/api/sales`):** `GET` (paginated + status/customer filters), `GET /{id}`, `POST`, `PUT /{id}`
- **Dashboard:** `GET /api/dashboard/stats` — KPI counts, revenue, chart breakdowns & upcoming task notifications

> Enum inputs accept both PDF labels (`Closed-Won`, `In Progress`, `Admin`, `Sales`) and enum names (`CLOSED_WON`, `IN_PROGRESS`, `ADMIN`, `SALES`).

---

## Testing
- **Backend Unit Tests (JUnit 5 + Mockito):**
  ```powershell
  cd crm-backend
  mvn test
  ```
- **Postman:** Import `postman/CRM_Software_API.postman_collection.json`. Run **1. Auth & Users → Login** first to auto-save the JWT token into `{{token}}`.

---

## Included Optional Enhancements
- **Dashboard Charts:** Sales Pipeline Value bar chart & Leads Breakdown donut chart (`Recharts`)
- **Dark Mode Toggle:** Persisted in `localStorage`
- **Task Notifications:** Header bell dropdown listing upcoming & overdue tasks (next 7 days)
- **CSV Export:** Export Customers, Leads, Tasks, and Sales reports directly from the UI
- **Pagination & Search:** Server-side Spring Data pagination across all CRM modules
