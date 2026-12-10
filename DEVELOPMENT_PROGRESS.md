# SCHOLARIO Development Progress

- [x] Phase 1: Architecture, database schema (Flyway migrations), RBAC matrix, API plan, project setup
- [x] Phase 2: Authentication, JWT, single-use refresh token rotation, password change (`POST /api/auth/change-password`), 12 roles, permissions, rate limiting, and school management
- [x] Phase 3: Admission workflow (interview scheduling, document verification, enrollment), visitor register, student CRUD, parent linking, enrollment history & documents, student ID card PDFs
- [x] Phase 4: Academic years, classes, sections, subjects, teacher assignments, and conflict-free timetable (including break periods) + PDF
- [x] Phase 5: Student attendance, bulk marking, percentage & low-attendance tracking, parent alerts, correction request/approval workflow, and staff attendance
- [x] Phase 6: Examinations, schedules, marks entry, verification, configurable grading scale, class ranks, and OpenPDF report cards
- [x] Phase 7: Class fee structures, invoices, discounts/scholarships, Razorpay sandbox HMAC verification, offline payments, receipts, refund requests/approvals, expenses
- [x] Phase 8: Homework, graded assignments creation, file submissions, custom teacher grading/feedback, and LMS study materials with file attachments
- [x] Phase 9: Library book catalog, book categories, issue/return/renew, reservations, overdue fines, lost/damaged status
- [x] Phase 10: Transport fleet (vehicles, drivers, routes, stops), capacity allocation & demo GPS telemetry + hostel buildings, rooms, allocations, attendance & complaints
- [x] Phase 11: Employee HR, salary structure configuration, staff attendance, leave workflow, payroll processing, OpenPDF payslips
- [x] Phase 12: Inventory/assets, suppliers, purchase orders, notifications broadcast & delivery preferences, events, certificates, role analytics, PDF/Excel/CSV reports
- [x] Phase 13: Remediation & Quality Hardening — eliminated secret/credential findings with fail-fast env config, extracted `SchoolScopedRepository`, decomposed service layer into 14 single-responsibility services, added `GlobalExceptionHandler` coverage, added 31 backend JUnit tests across 14 files and 16 frontend Vitest tests across 8 files, added MIT `LICENSE` and comprehensive documentation.
