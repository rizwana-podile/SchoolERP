package com.scholario.config;

import com.scholario.entity.*;
import com.scholario.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@Component
@Profile({"dev", "test"})
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final SchoolRepository schoolRepo;
    private final RoleRepository roleRepo;
    private final UserRepository userRepo;
    private final AcademicYearRepository ayRepo;
    private final DepartmentRepository deptRepo;
    private final ClassRoomRepository classRepo;
    private final SectionRepository sectionRepo;
    private final SubjectRepository subjectRepo;
    private final ClassSubjectRepository csRepo;
    private final TeacherRepository teacherRepo;
    private final TeacherAssignmentRepository taRepo;
    private final TimetableRepository ttRepo;
    private final TimetablePeriodRepository periodRepo;
    private final StudentRepository studentRepo;
    private final ParentRepository parentRepo;
    private final StudentParentRepository spRepo;
    private final StudentEnrollmentRepository enrollRepo;
    private final AdmissionRepository admRepo;
    private final VisitorRepository visitorRepo;
    private final AttendanceRepository attRepo;
    private final GradeRepository gradeRepo;
    private final ExaminationRepository examRepo;
    private final ExamScheduleRepository examSchedRepo;
    private final ExamSubjectRepository examSubjRepo;
    private final MarksRepository marksRepo;
    private final ReportCardRepository rcRepo;
    private final FeeCategoryRepository fcRepo;
    private final FeeStructureRepository fsRepo;
    private final DiscountRepository discRepo;
    private final ScholarshipRepository scholRepo;
    private final FeeInvoiceRepository invRepo;
    private final PaymentRepository payRepo;
    private final PaymentTransactionRepository ptxRepo;
    private final SchoolExpenseRepository expRepo;
    private final HomeworkRepository hwRepo;
    private final AssignmentRepository assignRepo;
    private final StudyMaterialRepository smRepo;
    private final BookCategoryRepository bcRepo;
    private final LibraryBookRepository bookRepo;
    private final BookIssueRepository issueRepo;
    private final TransportVehicleRepository vehicleRepo;
    private final DriverRepository driverRepo;
    private final TransportRouteRepository routeRepo;
    private final RouteStopRepository stopRepo;
    private final StudentTransportRepository stTransRepo;
    private final EmployeeRepository empRepo;
    private final SalaryStructureRepository ssRepo;
    private final PayrollRepository payrollRepo;
    private final PayslipRepository payslipRepo;
    private final HostelRepository hostelRepo;
    private final HostelRoomRepository roomRepo;
    private final RoomAllocationRepository allocRepo;
    private final SupplierRepository supplierRepo;
    private final InventoryItemRepository invItemRepo;
    private final AssetRepository assetRepo;
    private final SchoolEventRepository eventRepo;
    private final NotificationRepository notifRepo;
    private final SupportTicketRepository ticketRepo;
    private final CertificateRepository certRepo;
    private final SystemSettingRepository settingRepo;
    private final AuditLogRepository auditRepo;
    private final PasswordEncoder encoder;

    @Value("${DEMO_USER_PASSCODE:School@123}")
    private String demoPasscode;

    @Override
    @Transactional
    public void run(String... args) {
        if (schoolRepo.count() > 0) return;

        School s1 = schoolRepo.save(School.builder()
                .code("SCH-01").name("Scholario Public Academy (Demo)")
                .registrationNumber("CBSE-DL-2026-001").address("42 Knowledge Park, Sector 18")
                .city("New Delhi").district("South Delhi").stateName("Delhi").pinCode("110075")
                .contactNumber("+91-11-40928100").email("info@scholario.demo").website("https://scholario.demo")
                .principalName("Dr. Meenakshi Deshmukh").affiliationBoard("CBSE").schoolType("K12_PUBLIC")
                .workingDays("MON,TUE,WED,THU,FRI,SAT").schoolTimings("08:00 AM - 02:30 PM")
                .subscriptionPlan("ENTERPRISE").status("ACTIVE").build());

        schoolRepo.save(School.builder()
                .code("SCH-02").name("Horizon International School (Demo)")
                .registrationNumber("ICSE-KA-2026-014").address("88 Whitefield Main Road")
                .city("Bengaluru").district("Bengaluru Urban").stateName("Karnataka").pinCode("560066")
                .contactNumber("+91-80-28451200").email("contact@horizon.demo").principalName("Prof. Arvind Rao")
                .affiliationBoard("ICSE").schoolType("K12_PRIVATE").subscriptionPlan("PRO").status("ACTIVE").build());

        String pass = encoder.encode(demoPasscode);
        String[][] accounts = {
                {"SUPER_ADMIN", "Siddharth Verma (Demo)", "superadmin@scholario.demo"},
                {"SCHOOL_ADMIN", "Ananya Deshpande (Demo)", "schooladmin@scholario.demo"},
                {"PRINCIPAL", "Dr. Meenakshi Deshmukh (Demo)", "principal@scholario.demo"},
                {"TEACHER", "Raghavendra Iyer (Demo)", "teacher@scholario.demo"},
                {"STUDENT", "Aarav Sharma (Demo)", "student@scholario.demo"},
                {"PARENT", "Priya Sharma (Demo)", "parent@scholario.demo"},
                {"ACCOUNTANT", "Devendra Kulkarni (Demo)", "accountant@scholario.demo"},
                {"HR_MANAGER", "Kavita Menon (Demo)", "hr@scholario.demo"},
                {"LIBRARIAN", "Suresh Bansal (Demo)", "librarian@scholario.demo"},
                {"TRANSPORT_MANAGER", "Vikram Rathore (Demo)", "transport@scholario.demo"},
                {"RECEPTIONIST", "Neha Kapoor (Demo)", "admission@scholario.demo"},
                {"HOSTEL_WARDEN", "Rameshwar Tiwari (Demo)", "hostel@scholario.demo"}
        };
        Map<String, User> users = new HashMap<>();
        for (String[] a : accounts) {
            Role role = roleRepo.findByCode(a[0]).orElseThrow();
            users.put(a[0], userRepo.save(User.builder()
                    .schoolId(s1.getId()).fullName(a[1]).email(a[2])
                    .phone("9876543210").passwordHash(pass).status("ACTIVE").roles(Set.of(role)).build()));
        }

        AcademicYear ayPrev = ayRepo.save(AcademicYear.builder().schoolId(s1.getId()).name("2025-2026")
                .startDate(LocalDate.of(2025, 4, 1)).endDate(LocalDate.of(2026, 3, 31)).current(false).status("COMPLETED").build());
        AcademicYear ayCurr = ayRepo.save(AcademicYear.builder().schoolId(s1.getId()).name("2026-2027")
                .startDate(LocalDate.of(2026, 4, 1)).endDate(LocalDate.of(2027, 3, 31)).current(true).status("ACTIVE").build());

        Department dSci = deptRepo.save(Department.builder().schoolId(s1.getId()).code("DEPT-SCI").name("Science & Mathematics").departmentType("ACADEMIC").headName("Raghavendra Iyer").build());
        deptRepo.save(Department.builder().schoolId(s1.getId()).code("DEPT-HUM").name("Languages & Humanities").departmentType("ACADEMIC").headName("Sunita Bose").build());

        ClassRoom c9 = classRepo.save(ClassRoom.builder().schoolId(s1.getId()).academicYearId(ayCurr.getId()).name("Grade 9").numericLevel(9).description("Secondary Year 1").build());
        ClassRoom c10 = classRepo.save(ClassRoom.builder().schoolId(s1.getId()).academicYearId(ayCurr.getId()).name("Grade 10").numericLevel(10).description("Board Year").build());
        classRepo.save(ClassRoom.builder().schoolId(s1.getId()).academicYearId(ayCurr.getId()).name("Grade 11").numericLevel(11).description("Senior Secondary").build());

        Teacher t1 = teacherRepo.save(Teacher.builder()
                .schoolId(s1.getId()).userId(users.get("TEACHER").getId()).departmentId(dSci.getId())
                .employeeCode("TCH-1001").fullName("Raghavendra Iyer (Demo)").email("teacher@scholario.demo")
                .phone("9876501122").qualification("M.Sc. Mathematics, B.Ed").specialization("Mathematics & Physics")
                .joiningDate(LocalDate.of(2021, 6, 15)).build());

        Section s9A = sectionRepo.save(Section.builder().schoolId(s1.getId()).classRoomId(c9.getId()).name("A").capacity(40).roomNumber("R-101").build());
        Section s10A = sectionRepo.save(Section.builder().schoolId(s1.getId()).classRoomId(c10.getId()).name("A").capacity(40).roomNumber("R-201").classTeacherId(t1.getId()).build());
        sectionRepo.save(Section.builder().schoolId(s1.getId()).classRoomId(c10.getId()).name("B").capacity(40).roomNumber("R-202").build());

        Subject math = subjectRepo.save(Subject.builder().schoolId(s1.getId()).code("MATH-10").name("Mathematics").subjectType("CORE").maxMarks(100).passingMarks(35).build());
        Subject sci = subjectRepo.save(Subject.builder().schoolId(s1.getId()).code("SCI-10").name("Science").subjectType("CORE").maxMarks(100).passingMarks(35).build());
        Subject eng = subjectRepo.save(Subject.builder().schoolId(s1.getId()).code("ENG-10").name("English Literature").subjectType("CORE").maxMarks(100).passingMarks(35).build());
        Subject cs = subjectRepo.save(Subject.builder().schoolId(s1.getId()).code("CS-10").name("Computer Science").subjectType("ELECTIVE").maxMarks(100).passingMarks(35).build());

        for (Subject sub : List.of(math, sci, eng, cs)) {
            csRepo.save(ClassSubject.builder().schoolId(s1.getId()).academicYearId(ayCurr.getId()).classRoomId(c10.getId()).subjectId(sub.getId()).maxMarks(100).passingMarks(35).build());
        }
        taRepo.save(TeacherAssignment.builder().schoolId(s1.getId()).academicYearId(ayCurr.getId()).teacherId(t1.getId()).classRoomId(c10.getId()).sectionId(s10A.getId()).subjectId(math.getId()).build());
        taRepo.save(TeacherAssignment.builder().schoolId(s1.getId()).academicYearId(ayCurr.getId()).teacherId(t1.getId()).classRoomId(c10.getId()).sectionId(s10A.getId()).subjectId(sci.getId()).build());

        Timetable tt = ttRepo.save(Timetable.builder().schoolId(s1.getId()).academicYearId(ayCurr.getId()).classRoomId(c10.getId()).sectionId(s10A.getId()).title("Grade 10-A Weekly Timetable").effectiveFrom(LocalDate.of(2026, 4, 1)).build());
        periodRepo.save(TimetablePeriod.builder().schoolId(s1.getId()).timetableId(tt.getId()).dayOfWeek("MONDAY").periodNumber(1).startTime("08:00").endTime("08:50").subjectId(math.getId()).teacherId(t1.getId()).roomNumber("R-201").build());
        periodRepo.save(TimetablePeriod.builder().schoolId(s1.getId()).timetableId(tt.getId()).dayOfWeek("MONDAY").periodNumber(2).startTime("08:55").endTime("09:45").subjectId(sci.getId()).teacherId(t1.getId()).roomNumber("R-201").build());
        periodRepo.save(TimetablePeriod.builder().schoolId(s1.getId()).timetableId(tt.getId()).dayOfWeek("TUESDAY").periodNumber(1).startTime("08:00").endTime("08:50").subjectId(eng.getId()).teacherId(t1.getId()).roomNumber("R-201").build());

        Student st1 = studentRepo.save(Student.builder()
                .schoolId(s1.getId()).userId(users.get("STUDENT").getId()).admissionNumber("SCH-1-1001").studentCode("STU-1-1001")
                .fullName("Aarav Sharma (Demo)").dateOfBirth(LocalDate.of(2011, 5, 14)).gender("MALE").bloodGroup("O+")
                .phone("9876543210").email("student@scholario.demo").address("B-14 Vasant Kunj, New Delhi")
                .emergencyContact("Priya Sharma - 9876543211").admissionDate(LocalDate.of(2023, 4, 1))
                .academicYearId(ayCurr.getId()).currentClassId(c10.getId()).currentSectionId(s10A.getId()).rollNumber(1)
                .category("GENERAL").medicalNotes("No known allergies").status("ACTIVE").build());

        Student st2 = studentRepo.save(Student.builder()
                .schoolId(s1.getId()).admissionNumber("SCH-1-1002").studentCode("STU-1-1002")
                .fullName("Diya Nair (Demo)").dateOfBirth(LocalDate.of(2011, 8, 22)).gender("FEMALE").bloodGroup("A+")
                .phone("9876500022").email("diya.nair@scholario.demo").address("24 Saket Enclave, New Delhi")
                .emergencyContact("Rajesh Nair - 9876500023").admissionDate(LocalDate.of(2023, 4, 1))
                .academicYearId(ayCurr.getId()).currentClassId(c10.getId()).currentSectionId(s10A.getId()).rollNumber(2)
                .category("GENERAL").status("ACTIVE").build());

        enrollRepo.save(StudentEnrollment.builder().schoolId(s1.getId()).studentId(st1.getId()).academicYearId(ayPrev.getId()).classRoomId(c9.getId()).sectionId(s9A.getId()).rollNumber(1).enrollmentStatus("COMPLETED").build());
        enrollRepo.save(StudentEnrollment.builder().schoolId(s1.getId()).studentId(st1.getId()).academicYearId(ayCurr.getId()).classRoomId(c10.getId()).sectionId(s10A.getId()).rollNumber(1).enrollmentStatus("ENROLLED").build());
        enrollRepo.save(StudentEnrollment.builder().schoolId(s1.getId()).studentId(st2.getId()).academicYearId(ayCurr.getId()).classRoomId(c10.getId()).sectionId(s10A.getId()).rollNumber(2).enrollmentStatus("ENROLLED").build());

        Parent par1 = parentRepo.save(Parent.builder().schoolId(s1.getId()).userId(users.get("PARENT").getId())
                .fullName("Priya Sharma (Demo)").email("parent@scholario.demo").phone("9876543211")
                .occupation("Architect").address("B-14 Vasant Kunj, New Delhi").build());
        spRepo.save(StudentParent.builder().studentId(st1.getId()).parentId(par1.getId()).relationship("MOTHER").primaryContact(true).build());

        admRepo.save(Admission.builder().schoolId(s1.getId()).academicYearId(ayCurr.getId()).applicationNumber("ADM-2026-1001")
                .applicantName("Kabir Malhotra (Demo)").dateOfBirth(LocalDate.of(2012, 2, 10)).gender("MALE").targetClassId(c9.getId())
                .parentName("Sanjay Malhotra").parentPhone("9811122233").parentEmail("sanjay.m@demo.test")
                .previousSchool("Lotus Valley School").previousGrade("Grade 8").status("DOCS_VERIFIED").build());

        visitorRepo.save(Visitor.builder().schoolId(s1.getId()).visitorName("Sanjay Malhotra").phone("9811122233")
                .purpose("Admission Document Verification").whomToMeet("Admission Officer").status("CHECKED_IN").build());

        attRepo.save(Attendance.builder().schoolId(s1.getId()).academicYearId(ayCurr.getId()).studentId(st1.getId())
                .classRoomId(c10.getId()).sectionId(s10A.getId()).attendanceDate(LocalDate.now()).status("PRESENT").markedBy(users.get("TEACHER").getId()).build());
        attRepo.save(Attendance.builder().schoolId(s1.getId()).academicYearId(ayCurr.getId()).studentId(st2.getId())
                .classRoomId(c10.getId()).sectionId(s10A.getId()).attendanceDate(LocalDate.now()).status("PRESENT").markedBy(users.get("TEACHER").getId()).build());

        gradeRepo.save(Grade.builder().schoolId(s1.getId()).gradeLetter("A+").minPercentage(90).maxPercentage(100).gradePoint(10.0).description("Outstanding").build());
        gradeRepo.save(Grade.builder().schoolId(s1.getId()).gradeLetter("A").minPercentage(80).maxPercentage(89.99).gradePoint(9.0).description("Excellent").build());
        gradeRepo.save(Grade.builder().schoolId(s1.getId()).gradeLetter("B+").minPercentage(70).maxPercentage(79.99).gradePoint(8.0).description("Very Good").build());
        gradeRepo.save(Grade.builder().schoolId(s1.getId()).gradeLetter("B").minPercentage(60).maxPercentage(69.99).gradePoint(7.0).description("Good").build());
        gradeRepo.save(Grade.builder().schoolId(s1.getId()).gradeLetter("C").minPercentage(50).maxPercentage(59.99).gradePoint(6.0).description("Average").build());
        gradeRepo.save(Grade.builder().schoolId(s1.getId()).gradeLetter("D").minPercentage(35).maxPercentage(49.99).gradePoint(5.0).description("Pass").build());
        gradeRepo.save(Grade.builder().schoolId(s1.getId()).gradeLetter("F").minPercentage(0).maxPercentage(34.99).gradePoint(0.0).description("Needs Improvement").build());

        Examination exam1 = examRepo.save(Examination.builder().schoolId(s1.getId()).academicYearId(ayCurr.getId())
                .name("Midterm Examination 2026 (Demo)").category("MIDTERM")
                .startDate(LocalDate.now().minusDays(10)).endDate(LocalDate.now().minusDays(3))
                .status("PUBLISHED").verified(true).verifiedBy(users.get("PRINCIPAL").getId())
                .published(true).publishedAt(Instant.now()).rankEnabled(true).build());
        examSchedRepo.save(ExamSchedule.builder().examinationId(exam1.getId()).classRoomId(c10.getId()).subjectId(math.getId()).examDate(LocalDate.now().minusDays(10)).startTime("09:00").endTime("12:00").roomNumber("HALL-A").build());
        examSubjRepo.save(ExamSubject.builder().examinationId(exam1.getId()).classRoomId(c10.getId()).subjectId(math.getId()).maxMarks(100).passingMarks(35).build());
        examSubjRepo.save(ExamSubject.builder().examinationId(exam1.getId()).classRoomId(c10.getId()).subjectId(sci.getId()).maxMarks(100).passingMarks(35).build());

        marksRepo.save(Marks.builder().schoolId(s1.getId()).examinationId(exam1.getId()).studentId(st1.getId()).subjectId(math.getId()).maxMarks(100).passingMarks(35).obtainedMarks(92).gradeLetter("A+").passed(true).verified(true).enteredBy(users.get("TEACHER").getId()).build());
        marksRepo.save(Marks.builder().schoolId(s1.getId()).examinationId(exam1.getId()).studentId(st1.getId()).subjectId(sci.getId()).maxMarks(100).passingMarks(35).obtainedMarks(88).gradeLetter("A").passed(true).verified(true).enteredBy(users.get("TEACHER").getId()).build());
        rcRepo.save(ReportCard.builder().schoolId(s1.getId()).examinationId(exam1.getId()).studentId(st1.getId()).totalMarks(200).obtainedMarks(180).percentage(90.0).overallGrade("A+").resultStatus("PASS").classRank(1).build());

        FeeCategory fcTuition = fcRepo.save(FeeCategory.builder().schoolId(s1.getId()).code("TUITION").name("Tuition Fee").description("Quarterly tuition charges").build());
        FeeCategory fcLab = fcRepo.save(FeeCategory.builder().schoolId(s1.getId()).code("LAB").name("Science & Computer Lab Fee").description("Laboratory equipment fee").build());
        fsRepo.save(FeeStructure.builder().schoolId(s1.getId()).academicYearId(ayCurr.getId()).classRoomId(c10.getId()).feeCategoryId(fcTuition.getId()).amount(BigDecimal.valueOf(12000)).frequency("TERM").dueDay(10).build());
        fsRepo.save(FeeStructure.builder().schoolId(s1.getId()).academicYearId(ayCurr.getId()).classRoomId(c10.getId()).feeCategoryId(fcLab.getId()).amount(BigDecimal.valueOf(2500)).frequency("TERM").dueDay(10).build());
        discRepo.save(Discount.builder().schoolId(s1.getId()).name("Sibling Concession (10%)").discountType("PERCENTAGE").discountValue(BigDecimal.TEN).build());
        scholRepo.save(Scholarship.builder().schoolId(s1.getId()).name("Merit Excellence Scholarship").criteria("90%+ in Annual Exam").amount(BigDecimal.valueOf(5000)).build());

        FeeInvoice inv1 = invRepo.save(FeeInvoice.builder().schoolId(s1.getId()).studentId(st1.getId()).academicYearId(ayCurr.getId())
                .invoiceNumber("INV-DEMO-1001").title("Term 2 Tuition & Lab Fee (Demo)").installmentLabel("TERM-2")
                .dueDate(LocalDate.now().plusDays(12)).totalAmount(BigDecimal.valueOf(14500)).discountAmount(BigDecimal.ZERO)
                .lateFee(BigDecimal.ZERO).paidAmount(BigDecimal.ZERO).balanceAmount(BigDecimal.valueOf(14500)).status("PENDING").build());
        FeeInvoice inv2 = invRepo.save(FeeInvoice.builder().schoolId(s1.getId()).studentId(st1.getId()).academicYearId(ayCurr.getId())
                .invoiceNumber("INV-DEMO-1000").title("Term 1 Tuition & Lab Fee (Demo)").installmentLabel("TERM-1")
                .dueDate(LocalDate.now().minusDays(30)).totalAmount(BigDecimal.valueOf(14500)).discountAmount(BigDecimal.ZERO)
                .lateFee(BigDecimal.ZERO).paidAmount(BigDecimal.valueOf(14500)).balanceAmount(BigDecimal.ZERO).status("PAID").build());
        Payment p1 = payRepo.save(Payment.builder().schoolId(s1.getId()).invoiceId(inv2.getId()).studentId(st1.getId())
                .receiptNumber("RCPT-DEMO-9001").amount(BigDecimal.valueOf(14500)).paymentMethod("RAZORPAY_SANDBOX")
                .status("SUCCESS").paidByUserId(users.get("PARENT").getId()).remarks("Verified Sandbox Demo Settlement").build());
        ptxRepo.save(PaymentTransaction.builder().paymentId(p1.getId()).gatewayName("RAZORPAY_SANDBOX")
                .gatewayOrderId("order_sbx_demo9001").gatewayPaymentId("pay_sbx_demo9001").signatureVerified(true).sandboxMode(true).gatewayStatus("VERIFIED_PAID").build());
        expRepo.save(SchoolExpense.builder().schoolId(s1.getId()).category("UTILITIES").description("Campus Electricity & Solar Maintenance").amount(BigDecimal.valueOf(18500)).expenseDate(LocalDate.now().minusDays(4)).recordedBy(users.get("ACCOUNTANT").getId()).build());

        hwRepo.save(Homework.builder().schoolId(s1.getId()).classRoomId(c10.getId()).sectionId(s10A.getId()).subjectId(math.getId()).teacherId(t1.getId())
                .title("Quadratic Equations Practice Set (Demo)").instructions("Solve exercises 4.2 questions 1 to 10 in your notebook.").dueDate(LocalDate.now().plusDays(3)).build());
        assignRepo.save(Assignment.builder().schoolId(s1.getId()).classRoomId(c10.getId()).sectionId(s10A.getId()).subjectId(sci.getId()).teacherId(t1.getId())
                .title("Light Reflection & Refraction Lab Report").description("Submit your structured observation sheet with ray diagrams.").dueDate(Instant.now().plusSeconds(86400 * 5)).maxMarks(20).build());
        smRepo.save(StudyMaterial.builder().schoolId(s1.getId()).classRoomId(c10.getId()).subjectId(math.getId()).teacherId(t1.getId())
                .chapterName("Chapter 4: Quadratic Equations").title("Formula Sheet & Solved Examples (Demo)").materialType("NOTES")
                .externalUrl("https://ncert.nic.in/").description("Core reference worksheet for Grade 10 Mathematics.").build());

        BookCategory bcTech = bcRepo.save(BookCategory.builder().schoolId(s1.getId()).name("Science & Reference").build());
        LibraryBook b1 = bookRepo.save(LibraryBook.builder().schoolId(s1.getId()).categoryId(bcTech.getId()).isbn("978-8177091878")
                .title("Concepts of Physics Vol 1 (Demo)").author("H.C. Verma").publisher("Bharati Bhawan").edition("2024").totalCopies(5).availableCopies(4).shelfLocation("RACK-A2").build());
        bookRepo.save(LibraryBook.builder().schoolId(s1.getId()).categoryId(bcTech.getId()).isbn("978-0262033848")
                .title("Introduction to Algorithms").author("Cormen et al.").publisher("MIT Press").edition("4th").totalCopies(3).availableCopies(3).shelfLocation("RACK-CS1").build());
        issueRepo.save(BookIssue.builder().schoolId(s1.getId()).bookId(b1.getId()).borrowerUserId(users.get("STUDENT").getId())
                .borrowerName("Aarav Sharma (Demo)").borrowerRole("STUDENT").issueDate(LocalDate.now().minusDays(3)).dueDate(LocalDate.now().plusDays(11)).status("ISSUED").build());

        TransportVehicle v1 = vehicleRepo.save(TransportVehicle.builder().schoolId(s1.getId()).vehicleNumber("DL-1PC-4821").vehicleType("AC_SCHOOL_BUS").capacity(40).lastMaintenanceDate(LocalDate.now().minusDays(20)).gpsDemoLat(28.5355).gpsDemoLng(77.2090).build());
        Driver dr1 = driverRepo.save(Driver.builder().schoolId(s1.getId()).fullName("Mahesh Yadav (Demo)").phone("9810098100").licenseNumber("DL04-2019-008812").build());
        TransportRoute r1 = routeRepo.save(TransportRoute.builder().schoolId(s1.getId()).routeCode("RT-01").routeName("Vasant Kunj - Campus Express").vehicleId(v1.getId()).driverId(dr1.getId()).monthlyFee(BigDecimal.valueOf(1800)).scheduleSummary("07:10 AM Pickup / 02:45 PM Drop").build());
        RouteStop stop1 = stopRepo.save(RouteStop.builder().routeId(r1.getId()).stopName("Vasant Kunj Sector B Gate").stopOrder(1).pickupTime("07:15 AM").dropTime("03:05 PM").build());
        stopRepo.save(RouteStop.builder().routeId(r1.getId()).stopName("Munirka Metro Gate 2").stopOrder(2).pickupTime("07:30 AM").dropTime("02:55 PM").build());
        stTransRepo.save(StudentTransport.builder().schoolId(s1.getId()).studentId(st1.getId()).routeId(r1.getId()).stopId(stop1.getId()).status("ACTIVE").build());

        Employee e1 = empRepo.save(Employee.builder().schoolId(s1.getId()).userId(users.get("TEACHER").getId()).departmentId(dSci.getId())
                .employeeCode("EMP-1001").fullName("Raghavendra Iyer (Demo)").email("teacher@scholario.demo").phone("9876501122")
                .designation("Senior Mathematics Teacher").staffType("TEACHING").joiningDate(LocalDate.of(2021, 6, 15)).build());
        ssRepo.save(SalaryStructure.builder().schoolId(s1.getId()).employeeId(e1.getId()).basicSalary(BigDecimal.valueOf(55000))
                .hraAllowance(BigDecimal.valueOf(15000)).otherAllowances(BigDecimal.valueOf(5000)).pfDeduction(BigDecimal.valueOf(3600)).taxDeduction(BigDecimal.valueOf(2400)).build());
        Payroll pr1 = payrollRepo.save(Payroll.builder().schoolId(s1.getId()).employeeId(e1.getId()).payMonth(LocalDate.now().getMonthValue()).payYear(LocalDate.now().getYear())
                .basicSalary(BigDecimal.valueOf(55000)).allowances(BigDecimal.valueOf(20000)).bonus(BigDecimal.ZERO)
                .deductions(BigDecimal.valueOf(6000)).leaveDeductions(BigDecimal.ZERO).netSalary(BigDecimal.valueOf(69000)).status("PAID").paidAt(Instant.now()).build());
        payslipRepo.save(Payslip.builder().payrollId(pr1.getId()).payslipNumber("PSL-DEMO-1001").build());

        Hostel h1 = hostelRepo.save(Hostel.builder().schoolId(s1.getId()).name("Tagore Boys Hostel (Demo)").hostelType("BOYS").wardenName("Rameshwar Tiwari").totalRooms(24).build());
        HostelRoom rm101 = roomRepo.save(HostelRoom.builder().schoolId(s1.getId()).hostelId(h1.getId()).roomNumber("101").floorNumber(1).capacity(3).occupiedCount(1).monthlyFee(BigDecimal.valueOf(4500)).status("AVAILABLE").build());
        roomRepo.save(HostelRoom.builder().schoolId(s1.getId()).hostelId(h1.getId()).roomNumber("102").floorNumber(1).capacity(3).occupiedCount(0).monthlyFee(BigDecimal.valueOf(4500)).status("AVAILABLE").build());
        allocRepo.save(RoomAllocation.builder().schoolId(s1.getId()).roomId(rm101.getId()).studentId(st1.getId()).bedNumber("BED-1").status("ACTIVE").build());

        supplierRepo.save(Supplier.builder().schoolId(s1.getId()).name("Apex EduSupplies Pvt Ltd").contactPerson("Manoj Jain").phone("9822001100").email("sales@apexedu.demo").category("STATIONERY_LAB").build());
        invItemRepo.save(InventoryItem.builder().schoolId(s1.getId()).itemCode("INV-LAB-01").name("Compound Microscopes").category("LAB_EQUIPMENT").quantity(25).minThreshold(5).unit("UNITS").unitCost(BigDecimal.valueOf(4800)).location("Physics/Bio Lab").build());
        invItemRepo.save(InventoryItem.builder().schoolId(s1.getId()).itemCode("INV-STA-02").name("A4 Exam Answer Booklets").category("STATIONERY").quantity(8).minThreshold(20).unit("BUNDLES").unitCost(BigDecimal.valueOf(450)).location("Central Store").build());
        assetRepo.save(Asset.builder().schoolId(s1.getId()).assetTag("AST-IT-001").name("Smart Classroom Interactive Panel").category("IT_HARDWARE").assignedTo("Room R-201").conditionStatus("GOOD").purchaseDate(LocalDate.of(2025, 1, 10)).build());

        eventRepo.save(SchoolEvent.builder().schoolId(s1.getId()).title("Parent-Teacher Conference (Demo)").eventType("PTM").eventDate(LocalDate.now().plusDays(7)).targetRoles("ALL").description("Term progress review with class teachers.").build());
        eventRepo.save(SchoolEvent.builder().schoolId(s1.getId()).title("Annual Science & Robotics Expo").eventType("ACADEMIC").eventDate(LocalDate.now().plusDays(18)).targetRoles("ALL").description("Inter-house innovation showcase.").build());

        notifRepo.save(Notification.builder().schoolId(s1.getId()).targetRole("PARENT").title("Fee Invoice Published (Demo)")
                .message("Term 2 Fee Invoice " + inv1.getInvoiceNumber() + " is due on " + inv1.getDueDate()).channel("IN_APP").deliveryStatus("IN_APP_DELIVERED").build());
        ticketRepo.save(SupportTicket.builder().schoolId(s1.getId()).createdByUserId(users.get("PARENT").getId()).studentId(st1.getId())
                .category("PARENT_TEACHER").subject("Request for PTM Slot — Mathematics Progress").message("Kindly confirm Saturday 10:30 AM slot.").status("OPEN").build());
        certRepo.save(Certificate.builder().schoolId(s1.getId()).studentId(st1.getId()).certificateNumber("CERT-DEMO-2026-01")
                .certificateType("BONAFIDE").purpose("Passport Renewal Verification").issuedDate(LocalDate.now()).issuedBy(users.get("PRINCIPAL").getId()).build());
        settingRepo.save(SystemSetting.builder().schoolId(s1.getId()).settingKey("LIBRARY_FINE_PER_DAY").settingValue("5").description("Overdue fine per day in INR").build());
        auditRepo.save(AuditLog.builder().schoolId(s1.getId()).actorEmail("SYSTEM").action("SEED").entityName("School").entityId(s1.getId()).details("Initialized SCHOLARIO demo dataset").build());
    }
}
