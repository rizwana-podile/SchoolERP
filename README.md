# SCHOLARIO — Enterprise School ERP Management System

SCHOLARIO is a multi-school, database-driven Enterprise School ERP platform built with **Java 17, Spring Boot 3, Spring Security (JWT + refresh token rotation), Flyway, MySQL 8 / H2, OpenPDF, Apache POI (Excel/CSV), React 18, TypeScript, Vite, Tailwind CSS, Axios, React Hook Form, and Recharts**.

> **Honest Integration Notice:** Seeded institutions, student records, transport GPS telemetry (when `GPS_PROVIDER_URL` is unset), and Razorpay sandbox transactions (when live Razorpay test credentials are unset) are explicitly labeled as demo or sandbox mode. External SMTP/SMS deliveries record `PROVIDER_UNCONFIGURED` or `SIMULATED_LOCAL` rather than fabricating delivery receipts.

## System Architecture

The application follows a strict layered backend and modular feature-based frontend architecture:

- **Backend (`backend/`)**:
  - `controller/`: REST endpoints grouped by bounded domain (`AuthGovController`, `AcademicAdmissionController`, `AttendanceExamController`, `FinanceLmsLibraryController`, `OperationsAnalyticsController`).
  - `service/` & `service/impl/`: 14 single-responsibility domain services (`AuthGovService`, `AdmissionService`, `StudentService`, `AcademicTimetableService`, `AttendanceService`, `ExaminationService`, `FeePaymentService`, `LmsService`, `LibraryService`, `TransportService`, `HrPayrollService`, `HostelService`, `InventoryService`, `NotificationEventService`, `AnalyticsReportService`).
  - `repository/`: Spring Data JPA repositories backed by `SchoolScopedRepository<T, ID>` (`@NoRepositoryBean`) for standardized school-isolated queries.
  - `security/`: Stateless JWT authentication, single-use refresh token rotation, IP/user rate limiting, `TenantAccessHelper` for school/student/parent/teacher record isolation, and fail-fast production configuration (`JwtTokenProvider`, `MysqlDataSourceConfig`).
  - `resources/db/migration/`: Flyway versioned migrations managing the relational schema across H2 (`dev`/`test`) and MySQL 8 (`mysql`).
- **Frontend (`frontend/`)**:
  - `features/`: Dedicated workflow modules for all 12 institutional roles (`admissions`, `students`, `academics`, `attendance`, `examinations`, `fees`, `homework`, `library`, `transport`, `hostel`, `hr`, `inventory`, `notifications`, `reports`).
  - `services/api.ts`: Centralized Axios client with automatic single-flight JWT refresh retry (`POST /api/auth/refresh`) on HTTP `401`.
  - `components/` & `hooks/`: Shared UI primitives (`DataTable`, `Modal`, `ConfirmDialog`, `Panel`, `StatusBadge`, `KpiCard`) and `useApiResource`.

## Security and Access Control

- **Environment-Driven Secrets**: Zero credentials, database connection URLs, or signing keys are hardcoded in tracked source or YAML files. In `mysql` profile, `JwtTokenProvider` requires a >=32-byte `JWT_SECRET` and `MysqlDataSourceConfig` requires `DB_HOST`, `DB_NAME`, and non-blank `DB_PASSWORD`. In `dev`/`test` profiles, an ephemeral cryptographic HS256 key and random sandbox HMAC secret are generated at startup when omitted.
- **Least-Privilege Isolation**:
  - Students can only access their own profile, attendance, submissions, invoices, and published results.
  - Parents can only access linked children (`student_parents`).
  - Teachers can only mark attendance and inspect students in assigned sections.
  - Finance users have student `medicalNotes` stripped and are blocked from HR/payroll endpoints.
  - Published examinations cannot be altered by teachers; timetable periods reject teacher/room conflicts; transport and hostel allocations enforce seating/room capacity.
  - Users can rotate passwords anytime via `POST /api/auth/change-password` and the top-bar **Security** dialog.

## Prerequisites

- **Java**: JDK 17 (`JAVA_HOME` configured)
- **Build Tool**: Apache Maven 3.9+
- **Node.js**: v20+ and npm 10+
- **Database**: Embedded H2 (default `dev`/`test` profiles) or MySQL 8+ (`mysql` profile / Docker Compose)

## Environment Variables Configuration

Copy `.env.example` to `.env` for local MySQL or Docker Compose deployments and populate required secrets:

- **Core Database & Auth**: `SPRING_PROFILES_ACTIVE`, `SERVER_PORT`, `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `DB_ROOT_PASSWORD`, `JWT_SECRET`, `CORS_ALLOWED_ORIGINS`
- **Dev Seeding (dev/test only)**: `DEMO_USER_PASSCODE`, `VITE_SHOW_DEMO_ACCOUNTS`, `VITE_DEMO_PASSWORD`
- **Payment Gateway**: `RAZORPAY_KEY_ID`, `RAZORPAY_KEY_SECRET`, `RAZORPAY_SANDBOX_SECRET` (payments strictly require valid HMAC-SHA256 verification via `POST /api/fees/payments/verify`)
- **Optional Integrations**: `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD`, `SMTP_FROM`, `SMS_PROVIDER_URL`, `GPS_PROVIDER_URL`

## Running Locally and with Docker

### 1. Backend API (`http://localhost:8085`)
```bash
cd backend
mvn spring-boot:run
```
- Swagger / OpenAPI UI: `http://localhost:8085/swagger-ui.html`
- H2 Console (`dev` profile only): `http://localhost:8085/h2-console`

### 2. Frontend Web (`http://localhost:5175`)
```bash
cd frontend
npm ci
npm run dev
```

### 3. Docker Compose (MySQL 8 + Backend + Nginx Frontend)
Configure `.env` with `DB_PASSWORD`, `DB_ROOT_PASSWORD`, and a 32+ character `JWT_SECRET`, then run:
```bash
docker compose up --build
```

## Automated Testing and CI

CI runs on every push and pull request to `main` via `.github/workflows/ci.yml`.

### Backend Tests (JUnit 5 + Mockito + MockMvc)
```bash
cd backend
mvn -B test
```
Includes end-to-end MockMvc integration tests (`ScholarioIntegrationTest`) plus focused unit test suites covering `JwtTokenProvider`, `HmacUtil`, `FileUploadValidator`, `PdfReportUtil`, `ExcelExportUtil`, `TenantAccessHelper`, `AuthGovServiceImpl`, `AdmissionServiceImpl`, `AcademicTimetableServiceImpl`, `AttendanceServiceImpl`, `ExaminationServiceImpl`, `FeePaymentServiceImpl`, `LibraryServiceImpl`, `TransportServiceImpl`, `HrPayrollServiceImpl`, `HostelServiceImpl`, and `InventoryServiceImpl`.

### Frontend Tests & Production Build (Vitest + Testing Library + TypeScript)
```bash
cd frontend
npm test
npm run build
```

## 12 Role Workspaces & Dev Demo Accounts

Demo seeding runs **only** under `dev` and `test` Spring profiles (`DataSeeder`), reading the passcode from `DEMO_USER_PASSCODE` (defaulting locally in dev/test only when configured for quick testing — set `VITE_DEMO_PASSWORD` in `frontend/.env.local` if you want one-click dev autofill):

- Super Admin: `superadmin@scholario.demo`
- School Admin: `schooladmin@scholario.demo`
- Principal: `principal@scholario.demo`
- Teacher: `teacher@scholario.demo`
- Student: `student@scholario.demo`
- Parent / Guardian: `parent@scholario.demo`
- Accountant / Finance Manager: `accountant@scholario.demo`
- HR Manager: `hr@scholario.demo`
- Librarian: `librarian@scholario.demo`
- Transport Manager: `transport@scholario.demo`
- Receptionist / Admission Officer: `admission@scholario.demo`
- Hostel Warden: `hostel@scholario.demo`

## Documentation & Troubleshooting

Additional architectural and schema references are stored under [`docs/`](./docs):
- [`docs/architecture.md`](./docs/architecture.md)
- [`docs/database-schema.md`](./docs/database-schema.md)
- [`docs/api-documentation.md`](./docs/api-documentation.md)
- [`docs/role-permissions.md`](./docs/role-permissions.md)

**Common Issues**:
- **`JWT_SECRET environment variable must be configured`**: Set a >=32-byte `JWT_SECRET` when running with `-Dspring.profiles.active=mysql`.
- **`DB_PASSWORD environment variable must be configured`**: Populate `DB_PASSWORD` in `.env` before running MySQL or Docker Compose.
- **Port `8085` or `5175` in use**: Override `SERVER_PORT` or `vite --port`.
