# SCHOLARIO — REST API Specification

Base URL: `/api` | Auth: `Authorization: Bearer <jwt>` | Wrapper: `ApiResponse<T>` (`success`, `message`, `data`, `timestamp`)

## 1. Auth & Governance
- `GET /api/health` — Public health check
- `POST /api/auth/login` — Email + password login -> `accessToken`, `refreshToken`, `user`
- `POST /api/auth/refresh` — Rotate access token using refresh token
- `POST /api/auth/logout` — Revoke refresh token
- `POST /api/auth/register` — Public Parent/Admission applicant registration
- `POST /api/auth/forgot-password` & `POST /api/auth/reset-password`
- `GET/POST/PATCH /api/schools` — Super Admin multi-school management
- `GET/POST/PATCH /api/users` — User directory & role assignment
- `GET /api/roles` — Role & permission catalog
- `GET /api/audit-logs` — Filterable audit log viewer
- `GET/PUT /api/settings` — System & school settings

## 2. Admissions & Student Information
- `GET/POST /api/admissions` — Enquiries & applications (`POST /api/admissions/public` for landing page application)
- `POST /api/admissions/{id}/documents` — Upload applicant document
- `PATCH /api/admissions/{id}/verify` — Verify documents / schedule interview
- `POST /api/admissions/{id}/approve-enroll` — Approve admission, create Student + Enrollment + User + Parent link
- `GET/POST/PUT /api/students` — Search, filter, paginate, register, update students
- `POST /api/students/promote` — End-of-year class promotion preserving `student_enrollments` history
- `GET /api/students/{id}/id-card/pdf` — Download OpenPDF Student ID Card
- `GET/POST /api/parents` & `POST /api/parents/link` — Parent-student linking
- `GET/POST /api/visitors` — Reception visitor log

## 3. Academics & Timetable
- `GET/POST/PUT /api/academics/years` — Academic years
- `GET/POST /api/academics/departments` — Departments
- `GET/POST /api/academics/classes` & `GET/POST /api/academics/sections`
- `GET/POST /api/academics/subjects` & `POST /api/academics/class-subjects`
- `GET/POST /api/teachers` & `POST /api/teachers/assignments`
- `GET/POST/DELETE /api/timetables/periods` — Conflict-checked timetable scheduling
- `GET /api/timetables/pdf` — Download OpenPDF weekly timetable

## 4. Attendance & Examinations
- `GET /api/attendance` & `POST /api/attendance/bulk` — Class/section/date attendance marking (duplicate-safe)
- `GET/POST/PATCH /api/attendance/corrections` — Attendance correction requests & approval
- `GET/POST /api/exams` & `POST /api/exams/{id}/schedules` & `POST /api/exams/{id}/subjects`
- `GET/POST /api/exams/marks` — Marks entry & auto-grading
- `PATCH /api/exams/{id}/verify` & `PATCH /api/exams/{id}/publish` — Verification & immutable result publication
- `GET /api/exams/{examId}/report-card/{studentId}/pdf` — OpenPDF Report Card

## 5. Fees, Razorpay Sandbox & Finance
- `GET/POST /api/fees/categories`, `GET/POST /api/fees/structures`, `GET/POST /api/fees/discounts`, `GET/POST /api/fees/scholarships`
- `GET/POST /api/fees/invoices` & `POST /api/fees/invoices/generate`
- `POST /api/fees/payments/create-order` — Create Razorpay test order (or sandbox order when keys unset)
- `POST /api/fees/payments/verify` — Verify HMAC-SHA256 signature & settle invoice atomically
- `POST /api/fees/payments/offline` — Record Cash / UPI / Bank transfer
- `GET/POST/PATCH /api/fees/refunds` & `GET/POST /api/fees/expenses`
- `GET /api/fees/payments/{id}/receipt/pdf` — OpenPDF Payment Receipt

## 6. Homework, LMS, Library, Transport, HR, Payroll, Hostel, Inventory, Reports
- `GET/POST /api/homework`, `GET/POST /api/assignments`, `POST /api/assignments/{id}/submit`, `PATCH /api/assignments/submissions/{id}/grade`
- `GET/POST /api/lms/materials` (supports file upload & external links)
- `GET/POST /api/library/books`, `POST /api/library/issue`, `POST /api/library/return/{issueId}`, `POST /api/library/renew/{issueId}`, `POST /api/library/reserve`
- `GET/POST /api/transport/vehicles`, `GET/POST /api/transport/drivers`, `GET/POST /api/transport/routes`, `POST /api/transport/allocate`
- `GET/POST /api/hr/employees`, `POST /api/hr/attendance`, `GET/POST/PATCH /api/hr/leaves`, `GET/POST /api/hr/salary-structures`
- `POST /api/payroll/process`, `PATCH /api/payroll/{id}/approve`, `GET /api/payroll/{id}/payslip/pdf`
- `GET/POST /api/hostel/buildings`, `GET/POST /api/hostel/rooms`, `POST /api/hostel/allocate`, `POST /api/hostel/attendance`, `GET/POST/PATCH /api/hostel/complaints`
- `GET/POST /api/inventory/items`, `GET/POST /api/inventory/suppliers`, `GET/POST /api/inventory/purchase-orders`, `GET/POST /api/inventory/assets`
- `GET/POST /api/events`, `GET/POST/PATCH /api/notifications`, `GET/POST /api/communications`, `GET/POST /api/certificates`, `GET /api/certificates/{id}/pdf`
- `GET /api/analytics/dashboard` & `GET /api/reports/export` (supports `format=pdf|xlsx|csv`)
