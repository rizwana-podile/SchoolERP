-- SCHOLARIO Enterprise School ERP - V1 Initial Schema (MySQL 8 & H2 MODE=MySQL Compatible)

CREATE TABLE schools (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(160) NOT NULL,
    registration_number VARCHAR(80) UNIQUE,
    logo_url VARCHAR(255),
    address VARCHAR(255),
    city VARCHAR(80),
    district VARCHAR(80),
    state_name VARCHAR(80),
    pin_code VARCHAR(20),
    country VARCHAR(80) DEFAULT 'India',
    contact_number VARCHAR(40),
    email VARCHAR(150),
    website VARCHAR(180),
    principal_name VARCHAR(120),
    affiliation_board VARCHAR(40) NOT NULL DEFAULT 'CBSE',
    school_type VARCHAR(40) NOT NULL DEFAULT 'K12_PUBLIC',
    working_days VARCHAR(80) NOT NULL DEFAULT 'MON,TUE,WED,THU,FRI,SAT',
    school_timings VARCHAR(60) NOT NULL DEFAULT '08:00 AM - 02:30 PM',
    subscription_plan VARCHAR(40) NOT NULL DEFAULT 'ENTERPRISE',
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(80) NOT NULL,
    description VARCHAR(255)
);

CREATE TABLE permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(80) NOT NULL UNIQUE,
    module_name VARCHAR(60) NOT NULL,
    description VARCHAR(255)
);

CREATE TABLE role_permissions (
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES roles(id),
    FOREIGN KEY (permission_id) REFERENCES permissions(id)
);

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(40),
    password_hash VARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    reset_token VARCHAR(64),
    reset_token_expiry TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (school_id) REFERENCES schools(id)
);
CREATE INDEX idx_users_school ON users(school_id);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE refresh_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token VARCHAR(120) NOT NULL UNIQUE,
    expires_at TIMESTAMP NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE academic_years (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    name VARCHAR(40) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    is_current BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_school_acad_year (school_id, name),
    FOREIGN KEY (school_id) REFERENCES schools(id)
);

CREATE TABLE departments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    code VARCHAR(30) NOT NULL,
    name VARCHAR(100) NOT NULL,
    department_type VARCHAR(40) NOT NULL DEFAULT 'ACADEMIC',
    head_name VARCHAR(120),
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_school_dept (school_id, code),
    FOREIGN KEY (school_id) REFERENCES schools(id)
);

CREATE TABLE class_rooms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    academic_year_id BIGINT NOT NULL,
    name VARCHAR(60) NOT NULL,
    numeric_level INT NOT NULL DEFAULT 1,
    description VARCHAR(255),
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_school_year_class (school_id, academic_year_id, name),
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (academic_year_id) REFERENCES academic_years(id)
);

CREATE TABLE teachers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    user_id BIGINT UNIQUE,
    department_id BIGINT,
    employee_code VARCHAR(40) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    phone VARCHAR(40),
    qualification VARCHAR(120),
    specialization VARCHAR(120),
    joining_date DATE,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_school_teacher_code (school_id, employee_code),
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (department_id) REFERENCES departments(id)
);

CREATE TABLE sections (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    class_room_id BIGINT NOT NULL,
    name VARCHAR(30) NOT NULL,
    capacity INT NOT NULL DEFAULT 40,
    room_number VARCHAR(30),
    class_teacher_id BIGINT,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_class_section (class_room_id, name),
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (class_room_id) REFERENCES class_rooms(id),
    FOREIGN KEY (class_teacher_id) REFERENCES teachers(id)
);

CREATE TABLE subjects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    code VARCHAR(30) NOT NULL,
    name VARCHAR(120) NOT NULL,
    subject_type VARCHAR(30) NOT NULL DEFAULT 'CORE',
    max_marks INT NOT NULL DEFAULT 100,
    passing_marks INT NOT NULL DEFAULT 35,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_school_subject_code (school_id, code),
    FOREIGN KEY (school_id) REFERENCES schools(id)
);

CREATE TABLE class_subjects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    academic_year_id BIGINT NOT NULL,
    class_room_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    max_marks INT NOT NULL DEFAULT 100,
    passing_marks INT NOT NULL DEFAULT 35,
    UNIQUE KEY uk_class_subj_year (academic_year_id, class_room_id, subject_id),
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (academic_year_id) REFERENCES academic_years(id),
    FOREIGN KEY (class_room_id) REFERENCES class_rooms(id),
    FOREIGN KEY (subject_id) REFERENCES subjects(id)
);

CREATE TABLE teacher_assignments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    academic_year_id BIGINT NOT NULL,
    teacher_id BIGINT NOT NULL,
    class_room_id BIGINT NOT NULL,
    section_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    UNIQUE KEY uk_teacher_sec_subj (academic_year_id, section_id, subject_id),
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (academic_year_id) REFERENCES academic_years(id),
    FOREIGN KEY (teacher_id) REFERENCES teachers(id),
    FOREIGN KEY (class_room_id) REFERENCES class_rooms(id),
    FOREIGN KEY (section_id) REFERENCES sections(id),
    FOREIGN KEY (subject_id) REFERENCES subjects(id)
);

CREATE TABLE admissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    academic_year_id BIGINT,
    application_number VARCHAR(50) NOT NULL UNIQUE,
    applicant_name VARCHAR(120) NOT NULL,
    date_of_birth DATE NOT NULL,
    gender VARCHAR(20) NOT NULL,
    target_class_id BIGINT,
    parent_name VARCHAR(120) NOT NULL,
    parent_phone VARCHAR(40) NOT NULL,
    parent_email VARCHAR(150) NOT NULL,
    address VARCHAR(255),
    previous_school VARCHAR(160),
    previous_grade VARCHAR(40),
    interview_date TIMESTAMP,
    interview_notes VARCHAR(255),
    admission_fee_paid BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(40) NOT NULL DEFAULT 'ENQUIRY',
    remarks VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (academic_year_id) REFERENCES academic_years(id),
    FOREIGN KEY (target_class_id) REFERENCES class_rooms(id)
);

CREATE TABLE admission_documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    admission_id BIGINT NOT NULL,
    document_type VARCHAR(60) NOT NULL,
    file_name VARCHAR(180) NOT NULL,
    file_path VARCHAR(255) NOT NULL,
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    verified_by BIGINT,
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (admission_id) REFERENCES admissions(id)
);

CREATE TABLE students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    user_id BIGINT UNIQUE,
    admission_id BIGINT,
    admission_number VARCHAR(50) NOT NULL UNIQUE,
    student_code VARCHAR(50) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    date_of_birth DATE NOT NULL,
    gender VARCHAR(20) NOT NULL,
    blood_group VARCHAR(15),
    photo_url VARCHAR(255),
    phone VARCHAR(40),
    email VARCHAR(150),
    address VARCHAR(255),
    emergency_contact VARCHAR(120),
    previous_school VARCHAR(160),
    admission_date DATE NOT NULL,
    academic_year_id BIGINT NOT NULL,
    current_class_id BIGINT NOT NULL,
    current_section_id BIGINT NOT NULL,
    roll_number INT,
    category VARCHAR(40),
    medical_notes VARCHAR(500),
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (admission_id) REFERENCES admissions(id),
    FOREIGN KEY (academic_year_id) REFERENCES academic_years(id),
    FOREIGN KEY (current_class_id) REFERENCES class_rooms(id),
    FOREIGN KEY (current_section_id) REFERENCES sections(id)
);
CREATE INDEX idx_students_school_class ON students(school_id, current_class_id, current_section_id);

CREATE TABLE parents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    user_id BIGINT UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    phone VARCHAR(40) NOT NULL,
    occupation VARCHAR(100),
    address VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE student_parents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    parent_id BIGINT NOT NULL,
    relationship VARCHAR(30) NOT NULL DEFAULT 'GUARDIAN',
    primary_contact BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE KEY uk_student_parent (student_id, parent_id),
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (parent_id) REFERENCES parents(id)
);

CREATE TABLE student_enrollments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    academic_year_id BIGINT NOT NULL,
    class_room_id BIGINT NOT NULL,
    section_id BIGINT NOT NULL,
    roll_number INT,
    enrollment_status VARCHAR(30) NOT NULL DEFAULT 'ENROLLED',
    promoted_from_id BIGINT,
    enrolled_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_student_year_enroll (student_id, academic_year_id),
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (academic_year_id) REFERENCES academic_years(id),
    FOREIGN KEY (class_room_id) REFERENCES class_rooms(id),
    FOREIGN KEY (section_id) REFERENCES sections(id)
);

CREATE TABLE student_documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    document_type VARCHAR(60) NOT NULL,
    file_name VARCHAR(180) NOT NULL,
    file_path VARCHAR(255) NOT NULL,
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id)
);

CREATE TABLE timetables (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    academic_year_id BIGINT NOT NULL,
    class_room_id BIGINT NOT NULL,
    section_id BIGINT NOT NULL,
    title VARCHAR(120) NOT NULL,
    effective_from DATE,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_timetable_sec_year (academic_year_id, section_id),
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (academic_year_id) REFERENCES academic_years(id),
    FOREIGN KEY (class_room_id) REFERENCES class_rooms(id),
    FOREIGN KEY (section_id) REFERENCES sections(id)
);

CREATE TABLE timetable_periods (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    timetable_id BIGINT NOT NULL,
    day_of_week VARCHAR(15) NOT NULL,
    period_number INT NOT NULL,
    start_time VARCHAR(15) NOT NULL,
    end_time VARCHAR(15) NOT NULL,
    subject_id BIGINT,
    teacher_id BIGINT,
    substitute_teacher_id BIGINT,
    room_number VARCHAR(30),
    is_break BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE KEY uk_tt_day_period (timetable_id, day_of_week, period_number),
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (timetable_id) REFERENCES timetables(id),
    FOREIGN KEY (subject_id) REFERENCES subjects(id),
    FOREIGN KEY (teacher_id) REFERENCES teachers(id),
    FOREIGN KEY (substitute_teacher_id) REFERENCES teachers(id)
);

CREATE TABLE attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    academic_year_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    class_room_id BIGINT NOT NULL,
    section_id BIGINT NOT NULL,
    attendance_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    remarks VARCHAR(255),
    marked_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_student_att_date (student_id, attendance_date),
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (academic_year_id) REFERENCES academic_years(id),
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (class_room_id) REFERENCES class_rooms(id),
    FOREIGN KEY (section_id) REFERENCES sections(id)
);
CREATE INDEX idx_att_sec_date ON attendance(section_id, attendance_date);

CREATE TABLE attendance_corrections (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    attendance_id BIGINT NOT NULL,
    requested_by BIGINT NOT NULL,
    requested_status VARCHAR(30) NOT NULL,
    reason VARCHAR(255) NOT NULL,
    approval_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    reviewed_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (attendance_id) REFERENCES attendance(id)
);

CREATE TABLE grades (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    grade_letter VARCHAR(10) NOT NULL,
    min_percentage DOUBLE NOT NULL,
    max_percentage DOUBLE NOT NULL,
    grade_point DOUBLE NOT NULL,
    description VARCHAR(80),
    UNIQUE KEY uk_school_grade (school_id, grade_letter),
    FOREIGN KEY (school_id) REFERENCES schools(id)
);

CREATE TABLE examinations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    academic_year_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    category VARCHAR(40) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    verified_by BIGINT,
    published BOOLEAN NOT NULL DEFAULT FALSE,
    published_at TIMESTAMP,
    rank_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (academic_year_id) REFERENCES academic_years(id)
);

CREATE TABLE exam_schedules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    examination_id BIGINT NOT NULL,
    class_room_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    exam_date DATE NOT NULL,
    start_time VARCHAR(20) NOT NULL,
    end_time VARCHAR(20) NOT NULL,
    room_number VARCHAR(30),
    UNIQUE KEY uk_exam_cls_subj (examination_id, class_room_id, subject_id),
    FOREIGN KEY (examination_id) REFERENCES examinations(id),
    FOREIGN KEY (class_room_id) REFERENCES class_rooms(id),
    FOREIGN KEY (subject_id) REFERENCES subjects(id)
);

CREATE TABLE exam_subjects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    examination_id BIGINT NOT NULL,
    class_room_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    max_marks INT NOT NULL DEFAULT 100,
    passing_marks INT NOT NULL DEFAULT 35,
    UNIQUE KEY uk_ex_sub (examination_id, class_room_id, subject_id),
    FOREIGN KEY (examination_id) REFERENCES examinations(id),
    FOREIGN KEY (class_room_id) REFERENCES class_rooms(id),
    FOREIGN KEY (subject_id) REFERENCES subjects(id)
);

CREATE TABLE marks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    examination_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    max_marks INT NOT NULL DEFAULT 100,
    passing_marks INT NOT NULL DEFAULT 35,
    obtained_marks DOUBLE NOT NULL,
    grade_letter VARCHAR(10),
    passed BOOLEAN NOT NULL DEFAULT TRUE,
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    verified_by BIGINT,
    entered_by BIGINT,
    remarks VARCHAR(255),
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_exam_stu_subj (examination_id, student_id, subject_id),
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (examination_id) REFERENCES examinations(id),
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (subject_id) REFERENCES subjects(id)
);

CREATE TABLE report_cards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    examination_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    total_marks DOUBLE NOT NULL,
    obtained_marks DOUBLE NOT NULL,
    percentage DOUBLE NOT NULL,
    overall_grade VARCHAR(10) NOT NULL,
    result_status VARCHAR(20) NOT NULL,
    class_rank INT,
    generated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_rc_exam_stu (examination_id, student_id),
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (examination_id) REFERENCES examinations(id),
    FOREIGN KEY (student_id) REFERENCES students(id)
);

CREATE TABLE fee_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    code VARCHAR(40) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    UNIQUE KEY uk_school_feecat (school_id, code),
    FOREIGN KEY (school_id) REFERENCES schools(id)
);

CREATE TABLE fee_structures (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    academic_year_id BIGINT NOT NULL,
    class_room_id BIGINT NOT NULL,
    fee_category_id BIGINT NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    frequency VARCHAR(30) NOT NULL DEFAULT 'TERM',
    due_day INT NOT NULL DEFAULT 10,
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (academic_year_id) REFERENCES academic_years(id),
    FOREIGN KEY (class_room_id) REFERENCES class_rooms(id),
    FOREIGN KEY (fee_category_id) REFERENCES fee_categories(id)
);

CREATE TABLE discounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    discount_type VARCHAR(20) NOT NULL DEFAULT 'PERCENTAGE',
    discount_value DECIMAL(10,2) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (school_id) REFERENCES schools(id)
);

CREATE TABLE scholarships (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    criteria VARCHAR(255),
    amount DECIMAL(12,2) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (school_id) REFERENCES schools(id)
);

CREATE TABLE student_fees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    academic_year_id BIGINT NOT NULL,
    fee_category_id BIGINT NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    discount_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    net_amount DECIMAL(12,2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ASSIGNED',
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (academic_year_id) REFERENCES academic_years(id),
    FOREIGN KEY (fee_category_id) REFERENCES fee_categories(id)
);

CREATE TABLE fee_invoices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    academic_year_id BIGINT NOT NULL,
    invoice_number VARCHAR(50) NOT NULL UNIQUE,
    title VARCHAR(150) NOT NULL,
    installment_label VARCHAR(40) DEFAULT 'INSTALLMENT-1',
    due_date DATE NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    discount_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    late_fee DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    paid_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    balance_amount DECIMAL(12,2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (academic_year_id) REFERENCES academic_years(id)
);

CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    invoice_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    receipt_number VARCHAR(50) NOT NULL UNIQUE,
    amount DECIMAL(12,2) NOT NULL,
    payment_method VARCHAR(40) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'INITIATED',
    paid_by_user_id BIGINT,
    remarks VARCHAR(255),
    paid_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (invoice_id) REFERENCES fee_invoices(id),
    FOREIGN KEY (student_id) REFERENCES students(id)
);

CREATE TABLE payment_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    payment_id BIGINT NOT NULL,
    gateway_name VARCHAR(40) NOT NULL DEFAULT 'RAZORPAY_SANDBOX',
    gateway_order_id VARCHAR(100),
    gateway_payment_id VARCHAR(100),
    gateway_signature VARCHAR(255),
    signature_verified BOOLEAN NOT NULL DEFAULT FALSE,
    sandbox_mode BOOLEAN NOT NULL DEFAULT TRUE,
    gateway_status VARCHAR(40) NOT NULL DEFAULT 'CREATED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (payment_id) REFERENCES payments(id)
);

CREATE TABLE refunds (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    payment_id BIGINT NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    reason VARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'REQUESTED',
    approved_by BIGINT,
    processed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (payment_id) REFERENCES payments(id)
);

CREATE TABLE school_expenses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    category VARCHAR(60) NOT NULL,
    description VARCHAR(255) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    expense_date DATE NOT NULL,
    recorded_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (school_id) REFERENCES schools(id)
);

CREATE TABLE homework (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    class_room_id BIGINT NOT NULL,
    section_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    teacher_id BIGINT NOT NULL,
    title VARCHAR(160) NOT NULL,
    instructions VARCHAR(1000) NOT NULL,
    due_date DATE NOT NULL,
    attachment_url VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (class_room_id) REFERENCES class_rooms(id),
    FOREIGN KEY (section_id) REFERENCES sections(id),
    FOREIGN KEY (subject_id) REFERENCES subjects(id),
    FOREIGN KEY (teacher_id) REFERENCES teachers(id)
);

CREATE TABLE assignments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    class_room_id BIGINT NOT NULL,
    section_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    teacher_id BIGINT NOT NULL,
    title VARCHAR(160) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    due_date TIMESTAMP NOT NULL,
    max_marks INT NOT NULL DEFAULT 20,
    reference_file_url VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (class_room_id) REFERENCES class_rooms(id),
    FOREIGN KEY (section_id) REFERENCES sections(id),
    FOREIGN KEY (subject_id) REFERENCES subjects(id),
    FOREIGN KEY (teacher_id) REFERENCES teachers(id)
);

CREATE TABLE assignment_submissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    assignment_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    submission_text VARCHAR(1000),
    file_name VARCHAR(180),
    file_path VARCHAR(255),
    late_submission BOOLEAN NOT NULL DEFAULT FALSE,
    marks_awarded DOUBLE,
    feedback VARCHAR(500),
    status VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED',
    submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_assign_student (assignment_id, student_id),
    FOREIGN KEY (assignment_id) REFERENCES assignments(id),
    FOREIGN KEY (student_id) REFERENCES students(id)
);

CREATE TABLE study_materials (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    class_room_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    teacher_id BIGINT NOT NULL,
    chapter_name VARCHAR(120) NOT NULL,
    title VARCHAR(160) NOT NULL,
    material_type VARCHAR(30) NOT NULL DEFAULT 'NOTES',
    file_path VARCHAR(255),
    external_url VARCHAR(255),
    description VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (class_room_id) REFERENCES class_rooms(id),
    FOREIGN KEY (subject_id) REFERENCES subjects(id),
    FOREIGN KEY (teacher_id) REFERENCES teachers(id)
);

CREATE TABLE book_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    name VARCHAR(80) NOT NULL,
    UNIQUE KEY uk_school_bookcat (school_id, name),
    FOREIGN KEY (school_id) REFERENCES schools(id)
);

CREATE TABLE library_books (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    category_id BIGINT,
    isbn VARCHAR(40) NOT NULL,
    title VARCHAR(180) NOT NULL,
    author VARCHAR(120) NOT NULL,
    publisher VARCHAR(120),
    edition VARCHAR(40),
    total_copies INT NOT NULL DEFAULT 1,
    available_copies INT NOT NULL DEFAULT 1,
    shelf_location VARCHAR(40),
    status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_school_isbn (school_id, isbn),
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (category_id) REFERENCES book_categories(id)
);

CREATE TABLE book_issues (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    borrower_user_id BIGINT NOT NULL,
    borrower_name VARCHAR(120) NOT NULL,
    borrower_role VARCHAR(30) NOT NULL,
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE,
    overdue_fine DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    condition_note VARCHAR(120),
    status VARCHAR(30) NOT NULL DEFAULT 'ISSUED',
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (book_id) REFERENCES library_books(id),
    FOREIGN KEY (borrower_user_id) REFERENCES users(id)
);

CREATE TABLE book_reservations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    reserved_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (book_id) REFERENCES library_books(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE transport_vehicles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    vehicle_number VARCHAR(40) NOT NULL,
    vehicle_type VARCHAR(40) NOT NULL DEFAULT 'SCHOOL_BUS',
    capacity INT NOT NULL DEFAULT 40,
    last_maintenance_date DATE,
    maintenance_notes VARCHAR(255),
    gps_demo_lat DOUBLE DEFAULT 28.6139,
    gps_demo_lng DOUBLE DEFAULT 77.2090,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    UNIQUE KEY uk_school_vehicle (school_id, vehicle_number),
    FOREIGN KEY (school_id) REFERENCES schools(id)
);

CREATE TABLE drivers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    phone VARCHAR(40) NOT NULL,
    license_number VARCHAR(60) NOT NULL,
    attendance_status VARCHAR(30) DEFAULT 'PRESENT',
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    FOREIGN KEY (school_id) REFERENCES schools(id)
);

CREATE TABLE transport_routes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    route_code VARCHAR(30) NOT NULL,
    route_name VARCHAR(120) NOT NULL,
    vehicle_id BIGINT NOT NULL,
    driver_id BIGINT NOT NULL,
    monthly_fee DECIMAL(10,2) NOT NULL DEFAULT 1500.00,
    schedule_summary VARCHAR(120),
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    UNIQUE KEY uk_school_route (school_id, route_code),
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (vehicle_id) REFERENCES transport_vehicles(id),
    FOREIGN KEY (driver_id) REFERENCES drivers(id)
);

CREATE TABLE route_stops (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    route_id BIGINT NOT NULL,
    stop_name VARCHAR(120) NOT NULL,
    stop_order INT NOT NULL,
    pickup_time VARCHAR(20) NOT NULL,
    drop_time VARCHAR(20) NOT NULL,
    FOREIGN KEY (route_id) REFERENCES transport_routes(id)
);

CREATE TABLE student_transport (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL UNIQUE,
    route_id BIGINT NOT NULL,
    stop_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    allocated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (route_id) REFERENCES transport_routes(id),
    FOREIGN KEY (stop_id) REFERENCES route_stops(id)
);

CREATE TABLE employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    user_id BIGINT UNIQUE,
    department_id BIGINT,
    employee_code VARCHAR(40) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    phone VARCHAR(40),
    designation VARCHAR(80) NOT NULL,
    staff_type VARCHAR(30) NOT NULL DEFAULT 'TEACHING',
    joining_date DATE NOT NULL,
    performance_rating VARCHAR(40) DEFAULT 'MEETS_EXPECTATIONS',
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_school_emp (school_id, employee_code),
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (department_id) REFERENCES departments(id)
);

CREATE TABLE employee_attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    employee_id BIGINT NOT NULL,
    attendance_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    remarks VARCHAR(255),
    UNIQUE KEY uk_emp_att_date (employee_id, attendance_date),
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (employee_id) REFERENCES employees(id)
);

CREATE TABLE leave_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    employee_id BIGINT NOT NULL,
    leave_type VARCHAR(30) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    days_count INT NOT NULL,
    reason VARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    approved_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (employee_id) REFERENCES employees(id)
);

CREATE TABLE salary_structures (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    employee_id BIGINT NOT NULL UNIQUE,
    basic_salary DECIMAL(12,2) NOT NULL,
    hra_allowance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    other_allowances DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    pf_deduction DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    tax_deduction DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (employee_id) REFERENCES employees(id)
);

CREATE TABLE payrolls (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    employee_id BIGINT NOT NULL,
    pay_month INT NOT NULL,
    pay_year INT NOT NULL,
    basic_salary DECIMAL(12,2) NOT NULL,
    allowances DECIMAL(12,2) NOT NULL,
    bonus DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    deductions DECIMAL(12,2) NOT NULL,
    leave_deductions DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    net_salary DECIMAL(12,2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PROCESSED',
    approved_by BIGINT,
    paid_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_emp_pay_period (employee_id, pay_month, pay_year),
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (employee_id) REFERENCES employees(id)
);

CREATE TABLE payslips (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    payroll_id BIGINT NOT NULL UNIQUE,
    payslip_number VARCHAR(50) NOT NULL UNIQUE,
    generated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (payroll_id) REFERENCES payrolls(id)
);

CREATE TABLE hostels (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    hostel_type VARCHAR(30) NOT NULL DEFAULT 'BOYS',
    warden_name VARCHAR(120),
    total_rooms INT NOT NULL DEFAULT 20,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    FOREIGN KEY (school_id) REFERENCES schools(id)
);

CREATE TABLE hostel_rooms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    hostel_id BIGINT NOT NULL,
    room_number VARCHAR(30) NOT NULL,
    floor_number INT NOT NULL DEFAULT 1,
    capacity INT NOT NULL DEFAULT 4,
    occupied_count INT NOT NULL DEFAULT 0,
    monthly_fee DECIMAL(10,2) NOT NULL DEFAULT 3500.00,
    status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
    UNIQUE KEY uk_hostel_room (hostel_id, room_number),
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (hostel_id) REFERENCES hostels(id)
);

CREATE TABLE room_allocations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    bed_number VARCHAR(20),
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    allocated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    vacated_at TIMESTAMP,
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (room_id) REFERENCES hostel_rooms(id),
    FOREIGN KEY (student_id) REFERENCES students(id)
);

CREATE TABLE hostel_attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    hostel_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    attendance_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    UNIQUE KEY uk_hostel_att (student_id, attendance_date),
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (hostel_id) REFERENCES hostels(id),
    FOREIGN KEY (student_id) REFERENCES students(id)
);

CREATE TABLE hostel_complaints (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    hostel_id BIGINT NOT NULL,
    student_id BIGINT,
    title VARCHAR(140) NOT NULL,
    description VARCHAR(500) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    resolution_notes VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (hostel_id) REFERENCES hostels(id)
);

CREATE TABLE suppliers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    contact_person VARCHAR(100),
    phone VARCHAR(40),
    email VARCHAR(150),
    category VARCHAR(60),
    FOREIGN KEY (school_id) REFERENCES schools(id)
);

CREATE TABLE inventory_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    item_code VARCHAR(40) NOT NULL,
    name VARCHAR(140) NOT NULL,
    category VARCHAR(60) NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    min_threshold INT NOT NULL DEFAULT 10,
    unit VARCHAR(30) NOT NULL DEFAULT 'UNITS',
    unit_cost DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    location VARCHAR(100),
    UNIQUE KEY uk_school_inv (school_id, item_code),
    FOREIGN KEY (school_id) REFERENCES schools(id)
);

CREATE TABLE purchase_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    po_number VARCHAR(50) NOT NULL UNIQUE,
    supplier_id BIGINT NOT NULL,
    item_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    total_cost DECIMAL(12,2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ORDERED',
    ordered_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (supplier_id) REFERENCES suppliers(id),
    FOREIGN KEY (item_id) REFERENCES inventory_items(id)
);

CREATE TABLE assets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    asset_tag VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(140) NOT NULL,
    category VARCHAR(60) NOT NULL,
    assigned_to VARCHAR(120),
    condition_status VARCHAR(40) NOT NULL DEFAULT 'GOOD',
    purchase_date DATE,
    FOREIGN KEY (school_id) REFERENCES schools(id)
);

CREATE TABLE school_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    title VARCHAR(160) NOT NULL,
    event_type VARCHAR(40) NOT NULL,
    event_date DATE NOT NULL,
    end_date DATE,
    target_roles VARCHAR(200) NOT NULL DEFAULT 'ALL',
    description VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (school_id) REFERENCES schools(id)
);

CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT,
    user_id BIGINT,
    target_role VARCHAR(40),
    title VARCHAR(160) NOT NULL,
    message VARCHAR(500) NOT NULL,
    channel VARCHAR(30) NOT NULL DEFAULT 'IN_APP',
    delivery_status VARCHAR(40) NOT NULL DEFAULT 'IN_APP_DELIVERED',
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE notification_preferences (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    email_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    sms_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    in_app_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE certificates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    certificate_number VARCHAR(60) NOT NULL UNIQUE,
    certificate_type VARCHAR(40) NOT NULL,
    purpose VARCHAR(255),
    issued_date DATE NOT NULL,
    issued_by BIGINT,
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (student_id) REFERENCES students(id)
);

CREATE TABLE visitors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    visitor_name VARCHAR(120) NOT NULL,
    phone VARCHAR(40) NOT NULL,
    purpose VARCHAR(200) NOT NULL,
    whom_to_meet VARCHAR(120),
    check_in_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    check_out_at TIMESTAMP,
    status VARCHAR(30) NOT NULL DEFAULT 'CHECKED_IN',
    FOREIGN KEY (school_id) REFERENCES schools(id)
);

CREATE TABLE support_tickets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT NOT NULL,
    created_by_user_id BIGINT NOT NULL,
    assigned_to_user_id BIGINT,
    student_id BIGINT,
    category VARCHAR(40) NOT NULL DEFAULT 'PARENT_TEACHER',
    subject VARCHAR(160) NOT NULL,
    message VARCHAR(1000) NOT NULL,
    requested_meeting_date TIMESTAMP,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    reply_text VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (school_id) REFERENCES schools(id),
    FOREIGN KEY (created_by_user_id) REFERENCES users(id)
);

CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT,
    actor_user_id BIGINT,
    actor_email VARCHAR(150),
    action VARCHAR(80) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    entity_id BIGINT,
    details VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE system_settings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    school_id BIGINT,
    setting_key VARCHAR(100) NOT NULL,
    setting_value VARCHAR(500) NOT NULL,
    description VARCHAR(255),
    UNIQUE KEY uk_setting_school_key (school_id, setting_key)
);
