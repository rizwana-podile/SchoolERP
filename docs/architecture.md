# SCHOLARIO — Enterprise School ERP Architecture Blueprint

## 1. Overview
SCHOLARIO is a multi-school, multi-academic-year Enterprise Resource Planning (ERP) platform for educational institutions. It manages the complete academic, student, parent, HR/payroll, finance, examination, library, transport, hostel, inventory, communication, and document lifecycle with strict school-level data isolation and role-based access control (RBAC).

## 2. System Topology
```text
React 18 + TypeScript + Vite + Tailwind CSS (Port 5175)
   ├── Public Landing (/), Login (/login), Admission/Parent Registration (/register), Recovery (/forgot-password, /reset-password)
   └── 12 Role-Isolated Enterprise Workspaces (/:roleSlug/:module)
          │  REST/JSON + Multipart + PDF/XLSX/CSV Streams (/api/*)
          ▼
Spring Boot 3.2.3 API (Java 17, Port 8085)
   ├── security/      Stateless JWT Auth, Refresh Tokens, BCrypt, @PreAuthorize RBAC, SchoolTenantGuard, RateLimiter
   ├── controller/    Modular REST Controllers + OpenAPI/Swagger (/swagger-ui.html)
   ├── service/impl/  @Transactional Business Engines (Admission, Attendance, Marks/Grading, Fee/Razorpay Verify, Payroll, Library, Transport, Hostel, Inventory)
   ├── repository/    Spring Data JPA Repositories with School Isolation & Pagination
   ├── util/          OpenPDF Generators (Report Cards, Fee Receipts, Payslips, ID Cards, Certificates) + Apache POI Excel/CSV Exporter
   └── db/migration/  Flyway SQL Migrations (V1__init_schema.sql, V2__seed_rbac.sql)
          │
          ▼
MySQL 8 (Docker / Production)  |  H2 MySQL-Compatibility Mode (Local Development & Integration Tests)
```

## 3. Core Architectural Principles
1. **School-Level Data Isolation**: Every tenant-owned table includes `school_id`. Non-`SUPER_ADMIN` users are bound to their `UserPrincipal.schoolId` and cannot read or mutate another school's records.
2. **Least-Privilege Data Protection**:
   - Students can access only their own enrollment, attendance, marks, submissions, invoices, library issues, and transport/hostel records.
   - Parents can access only children explicitly linked via `student_parents`.
   - Teachers can access only classes/subjects assigned via `teacher_assignments` and `sections.class_teacher_id`.
   - Finance users cannot access confidential HR/medical notes.
3. **Immutable Audit Trail & Verified Payments**:
   - Sensitive state transitions (admissions, result publication, fee verification, refunds, payroll approval, role changes) emit entries to `audit_logs`.
   - Online fee payments use HMAC-SHA256 Razorpay signature verification on the backend; frontend responses alone never mark invoices as paid.
4. **Honest External Integrations**:
   - SMTP email, SMS gateway, Razorpay test mode, and GPS telemetry explicitly inspect environment configuration. When external providers are unconfigured, deliveries are recorded as `SIMULATED_LOCAL` or `PROVIDER_UNCONFIGURED` (never falsely marked `DELIVERED`), and transport GPS shows a clearly labeled demo mode.
