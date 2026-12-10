# SCHOLARIO — Role-Permission Matrix (12 Roles)

| Role Code | Route Slug | Scope | Primary Modules & Authorities |
|---|---|---|---|
| `SUPER_ADMIN` | `/super-admin` | Platform-wide | Manage schools, activate/deactivate schools, school admins, platform analytics, roles/permissions, global settings, audit logs |
| `SCHOOL_ADMIN` | `/school-admin` | Assigned School | School profile, academic years, classes/sections, subjects, admissions, students, teachers, staff, fees, events, reports |
| `PRINCIPAL` | `/principal` | Assigned School | Academic oversight, timetable approval, exam verification & result publication, leave approvals, analytics, certificates |
| `TEACHER` | `/teacher` | Assigned Classes/Subjects | View assigned timetable, mark student attendance, homework/assignments, LMS study materials, marks entry, parent messages, leave requests, payslips |
| `STUDENT` | `/student` | Own Records Only | Personal dashboard, timetable, own attendance, homework/assignment submission, LMS downloads, exam schedule, marks & PDF report card, fees, library, transport |
| `PARENT` | `/parent` | Linked Children Only | Linked child selector, children's attendance, marks & report cards, homework, fee invoices & Razorpay sandbox checkout, receipts, teacher communication, PTM requests |
| `ACCOUNTANT` | `/accountant` | Assigned School Finance | Fee categories, fee structures, invoice generation, cash/UPI/bank/online collection, discounts, scholarships, refunds, expenses, financial reports |
| `HR_MANAGER` | `/hr` | Assigned School HR | Employee directory, teacher profiles, staff attendance, leave approvals, salary structures, monthly payroll processing, payslip PDFs, HR reports |
| `LIBRARIAN` | `/librarian` | Assigned School Library | Book catalog, categories, issue/return/renew, reservations, overdue fine calculation, lost/damaged tracking, library reports |
| `TRANSPORT_MANAGER` | `/transport` | Assigned School Transport | Vehicles, drivers, routes, stops, capacity-checked student transport allocation, maintenance logs, demo GPS monitor, transport reports |
| `RECEPTIONIST` | `/admission` | Assigned School Front Desk | Admission enquiries, applications, document verification, interview scheduling, applicant enrollment, visitor register, admission reports |
| `HOSTEL_WARDEN` | `/hostel` | Assigned School Hostel | Hostel buildings, rooms, capacity-checked room allocations, hostel attendance, complaints/maintenance, hostel reports |

## Security Isolation Rules
- Students **never** access other students' profiles, medical notes, attendance, marks, or invoices.
- Parents **only** access students linked in `student_parents`.
- Teachers **only** mutate attendance/homework/marks for classes/subjects in their `teacher_assignments` or as class teacher.
- Accountants **cannot** read confidential employee HR documents or student medical notes.
- School-scoped roles (`SCHOOL_ADMIN`, `PRINCIPAL`, etc.) are automatically filtered by `UserPrincipal.schoolId`.
