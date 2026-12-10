# SCHOLARIO — Database Schema & Entity Relationship Design

## 1. Database Platform
- **Production / Docker**: MySQL 8.0 (`InnoDB`, `utf8mb4_unicode_ci`)
- **Development / Automated Tests**: H2 in `MODE=MySQL`
- **Migration Engine**: Flyway (`V1__init_schema.sql`, `V2__seed_rbac.sql`)

## 2. Core Entity Domains (72 Tables)

### A. Security, RBAC & Multi-School Governance
1. `schools` — Multi-tenant schools (name, code, registration_number, board CBSE/ICSE/STATE, school_type, timings, working_days, status)
2. `roles` — 12 system roles (`SUPER_ADMIN`, `SCHOOL_ADMIN`, `PRINCIPAL`, `TEACHER`, `STUDENT`, `PARENT`, `ACCOUNTANT`, `HR_MANAGER`, `LIBRARIAN`, `TRANSPORT_MANAGER`, `RECEPTIONIST`, `HOSTEL_WARDEN`)
3. `permissions` — Fine-grained module permissions (`code`, `module_name`)
4. `role_permissions` — Many-to-many role-permission mapping
5. `users` — Authenticated accounts (`school_id`, `full_name`, `email`, `phone`, `password_hash`, `status`, `reset_token`, `reset_token_expiry`)
6. `user_roles` — User-role assignment
7. `refresh_tokens` — Revocable JWT refresh token store
8. `audit_logs` — Immutable actor/action/entity/details/timestamp log
9. `system_settings` — Global & per-school settings (`setting_key`, `setting_value`, `school_id`)

### B. Academic Structure & Timetable
10. `academic_years` — Academic sessions (`name`, `start_date`, `end_date`, `is_current`)
11. `departments` — Academic & operational departments
12. `class_rooms` — Grades/Classes (`name`, `numeric_level`, `academic_year_id`)
13. `sections` — Sections per class (`name`, `capacity`, `class_teacher_id`)
14. `subjects` — Subject catalog (`code`, `name`, `max_marks`, `passing_marks`, `subject_type`)
15. `class_subjects` — Unique class-subject-academic_year mapping
16. `teachers` — Teacher profiles (`user_id`, `employee_code`, `qualification`, `specialization`)
17. `teacher_assignments` — Teacher-class-section-subject allocation
18. `timetables` — Timetable header per class/section/academic_year
19. `timetable_periods` — Day-of-week, period_number, time range, subject, teacher, substitute_teacher, room_number, break flag (unique constraints prevent teacher/room/period conflicts)

### C. Admissions & Student Information System
20. `admissions` — Enquiries & applications (`application_number`, `status`, `applicant_name`, `target_class_id`, `parent_name`, `previous_school`, `interview_date`, `admission_fee_paid`)
21. `admission_documents` — Uploaded application documents with verification status
22. `students` — Master student record (`admission_number`, `student_code`, `user_id`, `dob`, `gender`, `blood_group`, `medical_notes`, `current_class_id`, `current_section_id`, `roll_number`, `status`)
23. `parents` — Guardian records (`user_id`, `full_name`, `occupation`, `phone`, `email`, `address`)
24. `student_parents` — Links students and parents with relationship (`FATHER`, `MOTHER`, `GUARDIAN`, `primary_contact`)
25. `student_enrollments` — Academic-year enrollment history (supports class promotion & section transfer while preserving historical records)
26. `student_documents` — Verified student certificates & IDs

### D. Attendance, Examinations & LMS
27. `attendance` — Daily student attendance (`PRESENT`, `ABSENT`, `LATE`, `HALF_DAY`, `APPROVED_LEAVE`), unique on `(student_id, attendance_date)`
28. `attendance_corrections` — Correction requests & approval workflow
29. `examinations` — Exam definitions (`UNIT_TEST`, `MIDTERM`, `QUARTERLY`, `HALF_YEARLY`, `ANNUAL`, `published`)
30. `exam_schedules` — Exam dates, start/end times, room allocations
31. `exam_subjects` — Subject max/passing marks per exam
32. `marks` — Student subject marks (`obtained_marks`, `verified`, `verified_by`, `grade_letter`, `remarks`)
33. `grades` — Configurable school grading scale (`grade_letter`, `min_percentage`, `max_percentage`, `grade_point`)
34. `report_cards` — Generated result summary (`total_marks`, `obtained_marks`, `percentage`, `overall_grade`, `result_status`, `class_rank`)
35. `homework` — Class/section/subject homework tasks
36. `assignments` — Graded assignments with deadlines & max marks
37. `assignment_submissions` — Student submissions, file attachments, late flag, marks & teacher feedback
38. `study_materials` — Chapter-wise LMS notes, PDFs, worksheets, and external video links

### E. Fee Collection, Razorpay Sandbox & Finance
39. `fee_categories` — Admission, Tuition, Exam, Library, Lab, Transport, Hostel, Activity, Sports
40. `fee_structures` — Class-wise & academic-year fee configurations
41. `discounts` — Fee concessions & sibling/merit discounts
42. `scholarships` — Scholarship definitions
43. `student_fees` — Assigned fee items per student/year
44. `fee_invoices` — Generated invoices (`invoice_number`, `total_amount`, `discount_amount`, `late_fee`, `paid_amount`, `balance_amount`, `status`)
45. `payments` — Payment records (`CASH`, `UPI`, `BANK_TRANSFER`, `RAZORPAY_SANDBOX`)
46. `payment_transactions` — Razorpay order_id, payment_id, HMAC signature verification flag
47. `refunds` — Fee refund requests & approvals
48. `school_expenses` — Operational expense ledger

### F. Library, Transport, HR, Payroll, Hostel, Inventory & Operations
49. `book_categories`
50. `library_books` — ISBN, title, author, publisher, edition, total_copies, available_copies
51. `book_issues` — Issue, due date, return date, overdue fine, lost/damaged status
52. `book_reservations`
53. `transport_vehicles` — Vehicle number, type, capacity, status, maintenance date
54. `drivers` — Driver details, license number, phone
55. `transport_routes` — Route code, name, vehicle_id, driver_id, monthly_fee
56. `route_stops` — Ordered pickup/drop stops with timings
57. `student_transport` — Student-route-stop allocation (capacity enforced)
58. `employees` — Teaching & non-teaching staff HR records
59. `employee_attendance` — Staff daily attendance
60. `leave_requests` — Staff/teacher leave requests & approvals
61. `salary_structures` — Basic, HRA, allowances, PF/tax deductions
62. `payrolls` — Monthly payroll runs (unique on `employee_id, pay_month, pay_year`)
63. `payslips` — Finalized salary payment & downloadable payslip record
64. `hostels` — Hostel buildings (`BOYS`, `GIRLS`, `CO_ED`)
65. `hostel_rooms` — Room number, floor, capacity, occupied_count, monthly_fee
66. `room_allocations` — Active student room allocations (capacity & duplicate-active enforced)
67. `hostel_attendance` — Daily hostel roll call
68. `hostel_complaints` — Maintenance & resident complaints
69. `suppliers`
70. `inventory_items` — Equipment, furniture, lab, sports, stationery with reorder thresholds
71. `purchase_orders`
72. `assets` — Tracked school assets & allocations
73. `school_events` — Calendar events, holidays, exams, PTMs
74. `notifications` & `notification_preferences`
75. `certificates` — Issued Bonafide, Transfer, Study, Character certificates
76. `visitors` — Reception visitor log
77. `support_tickets` — Parent/student communication & PTMs / helpdesk
