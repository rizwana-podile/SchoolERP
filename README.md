# SCHOLARIO — Enterprise School ERP Management System

SCHOLARIO is a complete, multi-school, database-driven Enterprise School ERP built with **Java 17, Spring Boot 3, Spring Security JWT, Flyway, MySQL 8 / H2, OpenPDF, Apache POI (Excel/CSV), React 18, TypeScript, Vite, Tailwind CSS, Axios, React Hook Form, and Recharts**.

> **Honest Integration Notice:** Seeded institutions, student records, transport GPS telemetry (when no GPS provider is configured), and Razorpay sandbox transactions (when live Razorpay test credentials are not set) are clearly labeled as demo/sandbox mode. External SMTP/SMS deliveries record `PROVIDER_UNCONFIGURED` or `SIMULATED_LOCAL` rather than faking external confirmations.

## Running Locally

### 1. Backend API (`http://localhost:8085`)
```bash
cd backend
mvn spring-boot:run
# Or build & run JAR:
mvn package
java -jar target/scholario-erp-backend-1.0.0.jar
```
- Swagger / OpenAPI UI: `http://localhost:8085/swagger-ui.html`
- H2 Console (`dev` profile): `http://localhost:8085/h2-console`

### 2. Frontend Web (`http://localhost:5175`)
```bash
cd frontend
npm install
npm run dev
```

### 3. Docker Compose (MySQL 8 + Spring Boot + React)
```bash
docker compose up --build
```

## 12 Role Demo Accounts (`School@123` — Dev Only)
- Super Admin: `superadmin@scholario.demo`
- School Admin: `schooladmin@scholario.demo`
- Principal: `principal@scholario.demo`
- Teacher: `teacher@scholario.demo`
- Student: `student@scholario.demo`
- Parent: `parent@scholario.demo`
- Accountant: `accountant@scholario.demo`
- HR Manager: `hr@scholario.demo`
- Librarian: `librarian@scholario.demo`
- Transport Manager: `transport@scholario.demo`
- Receptionist / Admission Officer: `admission@scholario.demo`
- Hostel Warden: `hostel@scholario.demo`
