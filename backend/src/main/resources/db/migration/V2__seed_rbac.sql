-- SCHOLARIO Enterprise School ERP - V2 Seed 12 Roles & Permissions

INSERT INTO roles (code, name, description) VALUES
('SUPER_ADMIN', 'Super Administrator', 'Multi-school platform governance, analytics, and RBAC'),
('SCHOOL_ADMIN', 'School Administrator', 'Complete single-school administrative and academic control'),
('PRINCIPAL', 'Principal', 'Academic leadership, exam verification, leaves, and school analytics'),
('TEACHER', 'Teacher', 'Assigned classes, attendance, homework, LMS, and marks entry'),
('STUDENT', 'Student', 'Personal timetable, attendance, homework, results, fees, and library'),
('PARENT', 'Parent / Guardian', 'Linked children monitoring, fee payment, and teacher communication'),
('ACCOUNTANT', 'Accountant / Finance Manager', 'Fee structures, invoices, Razorpay sandbox verification, refunds, expenses'),
('HR_MANAGER', 'HR Manager', 'Staff profiles, attendance, leaves, salary structures, and payroll'),
('LIBRARIAN', 'Librarian', 'Book catalog, issue/return/renew, reservations, and overdue fines'),
('TRANSPORT_MANAGER', 'Transport Manager', 'Fleet vehicles, drivers, routes, stops, capacity allocation, and maintenance'),
('RECEPTIONIST', 'Receptionist / Admission Officer', 'Admission enquiries, applications, interviews, enrollment, and visitor register'),
('HOSTEL_WARDEN', 'Hostel Warden', 'Hostel buildings, rooms, bed allocation, attendance, and complaints');

INSERT INTO permissions (code, module_name, description) VALUES
('SCHOOL_MANAGE', 'SCHOOLS', 'Create, update, and toggle schools'),
('RBAC_MANAGE', 'SECURITY', 'Manage users, roles, and system settings'),
('AUDIT_VIEW', 'AUDIT', 'View immutable platform audit logs'),
('ADMISSION_MANAGE', 'ADMISSIONS', 'Process enquiries, applications, interviews, and enrollments'),
('STUDENT_MANAGE', 'STUDENTS', 'Register, update, promote, and manage student profiles'),
('ACADEMIC_MANAGE', 'ACADEMICS', 'Manage academic years, classes, sections, subjects, and timetables'),
('ATTENDANCE_MARK', 'ATTENDANCE', 'Mark and approve student attendance'),
('EXAM_MANAGE', 'EXAMINATIONS', 'Manage exams, marks entry, verification, and result publication'),
('FEE_MANAGE', 'FINANCE', 'Manage fee structures, invoices, payments, refunds, and expenses'),
('HOMEWORK_LMS', 'LMS', 'Create homework, assignments, and study materials'),
('LIBRARY_MANAGE', 'LIBRARY', 'Manage books, issues, returns, and fines'),
('TRANSPORT_MANAGE', 'TRANSPORT', 'Manage vehicles, drivers, routes, and student allocations'),
('HR_PAYROLL', 'HR', 'Manage employees, leaves, salary structures, and payroll'),
('HOSTEL_MANAGE', 'HOSTEL', 'Manage hostels, rooms, allocations, and complaints'),
('INVENTORY_MANAGE', 'INVENTORY', 'Manage inventory stock, suppliers, purchase orders, and assets'),
('REPORT_EXPORT', 'REPORTS', 'Generate and export PDF, Excel, and CSV reports');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r CROSS JOIN permissions p WHERE r.code = 'SUPER_ADMIN';

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.code IN ('SCHOOL_ADMIN', 'PRINCIPAL')
  AND p.code IN ('ADMISSION_MANAGE','STUDENT_MANAGE','ACADEMIC_MANAGE','ATTENDANCE_MARK','EXAM_MANAGE','FEE_MANAGE','HOMEWORK_LMS','LIBRARY_MANAGE','TRANSPORT_MANAGE','HR_PAYROLL','HOSTEL_MANAGE','INVENTORY_MANAGE','REPORT_EXPORT');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p WHERE r.code = 'TEACHER' AND p.code IN ('ATTENDANCE_MARK','EXAM_MANAGE','HOMEWORK_LMS');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p WHERE r.code = 'ACCOUNTANT' AND p.code IN ('FEE_MANAGE','REPORT_EXPORT');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p WHERE r.code = 'HR_MANAGER' AND p.code IN ('HR_PAYROLL','REPORT_EXPORT');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p WHERE r.code = 'LIBRARIAN' AND p.code IN ('LIBRARY_MANAGE','REPORT_EXPORT');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p WHERE r.code = 'TRANSPORT_MANAGER' AND p.code IN ('TRANSPORT_MANAGE','REPORT_EXPORT');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p WHERE r.code = 'RECEPTIONIST' AND p.code IN ('ADMISSION_MANAGE','STUDENT_MANAGE');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p WHERE r.code = 'HOSTEL_WARDEN' AND p.code IN ('HOSTEL_MANAGE','REPORT_EXPORT');
