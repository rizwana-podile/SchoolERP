package com.scholario.service.impl;

import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import com.scholario.security.TenantAccessHelper;
import com.scholario.security.UserPrincipal;
import com.scholario.service.FinanceLmsLibraryService;
import com.scholario.util.HmacUtil;
import com.scholario.util.PdfReportUtil;
import com.scholario.validation.FileUploadValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
public class FinanceLmsLibraryServiceImpl implements FinanceLmsLibraryService {

    private final FeeCategoryRepository fcRepo;
    private final FeeStructureRepository fsRepo;
    private final DiscountRepository discRepo;
    private final ScholarshipRepository scholRepo;
    private final FeeInvoiceRepository invRepo;
    private final PaymentRepository payRepo;
    private final PaymentTransactionRepository ptxRepo;
    private final RefundRepository refundRepo;
    private final SchoolExpenseRepository expRepo;
    private final StudentRepository studentRepo;
    private final AcademicYearRepository ayRepo;
    private final SchoolRepository schoolRepo;
    private final NotificationRepository notifRepo;
    private final HomeworkRepository hwRepo;
    private final AssignmentRepository assignRepo;
    private final AssignmentSubmissionRepository subRepo;
    private final StudyMaterialRepository smRepo;
    private final TeacherRepository teacherRepo;
    private final BookCategoryRepository bcRepo;
    private final LibraryBookRepository bookRepo;
    private final BookIssueRepository issueRepo;
    private final BookReservationRepository resRepo;
    private final UserRepository userRepo;
    private final SystemSettingRepository settingRepo;
    private final FileUploadValidator fileValidator;
    private final TenantAccessHelper tenant;

    @Value("${app.razorpay.key-id:}")
    private String razorpayKeyId;
    @Value("${app.razorpay.key-secret:}")
    private String razorpayKeySecret;
    @Value("${app.razorpay.sandbox-secret:}")
    private String sandboxSecret;

    private volatile String ephemeralSandboxSecret;

    private String resolveGatewaySecret() {
        if (razorpayKeySecret != null && !razorpayKeySecret.isBlank()) {
            return razorpayKeySecret;
        }
        if (sandboxSecret != null && !sandboxSecret.isBlank()) {
            return sandboxSecret;
        }
        if (ephemeralSandboxSecret == null) {
            synchronized (this) {
                if (ephemeralSandboxSecret == null) {
                    byte[] raw = new byte[32];
                    new java.security.SecureRandom().nextBytes(raw);
                    StringBuilder sb = new StringBuilder(64);
                    for (byte b : raw) sb.append(String.format("%02x", b));
                    ephemeralSandboxSecret = sb.toString();
                }
            }
        }
        return ephemeralSandboxSecret;
    }

    @Override public List<FeeCategory> listFeeCategories() { return fcRepo.findBySchoolIdOrderByNameAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public FeeCategory createFeeCategory(FeeCategory fc) { fc.setSchoolId(tenant.current().getSchoolId()); return fcRepo.save(fc); }

    @Override public List<FeeStructure> listFeeStructures() { return fsRepo.findBySchoolId(tenant.current().getSchoolId()); }
    @Override @Transactional public FeeStructure createFeeStructure(FeeStructure fs) {
        Long sid = tenant.current().getSchoolId();
        fs.setSchoolId(sid);
        if (fs.getAcademicYearId() == null) fs.setAcademicYearId(ayRepo.findBySchoolIdAndCurrentTrue(sid).orElseThrow().getId());
        return fsRepo.save(fs);
    }

    @Override public List<Discount> listDiscounts() { return discRepo.findBySchoolId(tenant.current().getSchoolId()); }
    @Override @Transactional public Discount createDiscount(Discount d) { d.setSchoolId(tenant.current().getSchoolId()); return discRepo.save(d); }

    @Override public List<Scholarship> listScholarships() { return scholRepo.findBySchoolId(tenant.current().getSchoolId()); }
    @Override @Transactional public Scholarship createScholarship(Scholarship s) { s.setSchoolId(tenant.current().getSchoolId()); return scholRepo.save(s); }

    @Override
    public List<FeeInvoice> listInvoices(Long studentId) {
        UserPrincipal p = tenant.current();
        if ("STUDENT".equals(p.getRoleCode())) {
            Student own = tenant.getOwnStudentOrThrow(p.getId());
            return invRepo.findByStudentIdOrderByDueDateDesc(own.getId());
        }
        if ("PARENT".equals(p.getRoleCode())) {
            List<Long> kids = tenant.getLinkedChildIds(p.getId());
            if (studentId != null) {
                if (!kids.contains(studentId)) throw AppException.forbidden("Not linked to student");
                return invRepo.findByStudentIdOrderByDueDateDesc(studentId);
            }
            return kids.stream().flatMap(k -> invRepo.findByStudentIdOrderByDueDateDesc(k).stream()).toList();
        }
        return studentId != null ? invRepo.findByStudentIdOrderByDueDateDesc(studentId)
                : invRepo.findBySchoolIdOrderByCreatedAtDesc(p.getSchoolId());
    }

    @Override
    @Transactional
    public FeeInvoice createInvoice(FeeInvoice inv) {
        Long sid = tenant.current().getSchoolId();
        Student s = studentRepo.findById(inv.getStudentId()).orElseThrow(() -> AppException.notFound("Student not found"));
        tenant.assertSchoolMatch(s.getSchoolId());
        inv.setSchoolId(sid);
        if (inv.getAcademicYearId() == null) inv.setAcademicYearId(s.getAcademicYearId());
        inv.setInvoiceNumber("INV-" + System.currentTimeMillis() % 10000000);
        BigDecimal net = inv.getTotalAmount().subtract(inv.getDiscountAmount() != null ? inv.getDiscountAmount() : BigDecimal.ZERO)
                .add(inv.getLateFee() != null ? inv.getLateFee() : BigDecimal.ZERO);
        inv.setPaidAmount(BigDecimal.ZERO);
        inv.setBalanceAmount(net.max(BigDecimal.ZERO));
        inv.setStatus("PENDING");
        return invRepo.save(inv);
    }

    @Override
    @Transactional
    public FeeInvoice generateClassInvoice(Long studentId, String title, String installmentLabel, BigDecimal discountAmount) {
        Student s = studentRepo.findById(studentId).orElseThrow(() -> AppException.notFound("Student not found"));
        tenant.assertSchoolMatch(s.getSchoolId());
        List<FeeStructure> structs = fsRepo.findBySchoolIdAndClassRoomIdAndAcademicYearId(s.getSchoolId(), s.getCurrentClassId(), s.getAcademicYearId());
        BigDecimal total = structs.stream().map(FeeStructure::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (total.compareTo(BigDecimal.ZERO) <= 0) total = BigDecimal.valueOf(12500);
        BigDecimal disc = discountAmount != null ? discountAmount : BigDecimal.ZERO;
        BigDecimal bal = total.subtract(disc).max(BigDecimal.ZERO);
        FeeInvoice inv = invRepo.save(FeeInvoice.builder()
                .schoolId(s.getSchoolId()).studentId(s.getId()).academicYearId(s.getAcademicYearId())
                .invoiceNumber("INV-" + s.getId() + "-" + (System.currentTimeMillis() % 100000))
                .title(title != null ? title : "Term Fee Invoice")
                .installmentLabel(installmentLabel != null ? installmentLabel : "TERM-1")
                .dueDate(LocalDate.now().plusDays(15))
                .totalAmount(total).discountAmount(disc).lateFee(BigDecimal.ZERO)
                .paidAmount(BigDecimal.ZERO).balanceAmount(bal).status("PENDING").build());
        tenant.audit(s.getSchoolId(), "CREATE", "FeeInvoice", inv.getId(), "Generated invoice " + inv.getInvoiceNumber());
        return inv;
    }

    @Override
    @Transactional
    public Map<String, Object> createPaymentOrder(CreateOrderRequest req) {
        FeeInvoice inv = invRepo.findById(req.invoiceId()).orElseThrow(() -> AppException.notFound("Invoice not found"));
        Student s = studentRepo.findById(inv.getStudentId()).orElseThrow();
        tenant.assertStudentAccess(s);
        if (req.amount().compareTo(inv.getBalanceAmount()) > 0) {
            throw AppException.badRequest("Payment amount exceeds remaining invoice balance");
        }
        boolean sandbox = razorpayKeySecret == null || razorpayKeySecret.isBlank();
        String secret = resolveGatewaySecret();
        String orderId = "order_" + (sandbox ? "sbx_" : "rzp_") + UUID.randomUUID().toString().replace("-", "").substring(0, 14);
        String receiptNo = "RCPT-" + System.currentTimeMillis() % 10000000;

        Payment pay = payRepo.save(Payment.builder()
                .schoolId(inv.getSchoolId()).invoiceId(inv.getId()).studentId(s.getId())
                .receiptNumber(receiptNo).amount(req.amount())
                .paymentMethod(sandbox ? "RAZORPAY_SANDBOX" : "RAZORPAY_TEST")
                .status("INITIATED").paidByUserId(tenant.current().getId())
                .remarks("Awaiting gateway signature verification").build());
        PaymentTransaction tx = ptxRepo.save(PaymentTransaction.builder()
                .paymentId(pay.getId())
                .gatewayName(sandbox ? "RAZORPAY_SANDBOX" : "RAZORPAY_TEST")
                .gatewayOrderId(orderId).sandboxMode(sandbox)
                .signatureVerified(false).gatewayStatus("CREATED").build());

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("paymentId", pay.getId());
        resp.put("transactionId", tx.getId());
        resp.put("gatewayOrderId", orderId);
        resp.put("amount", req.amount());
        resp.put("currency", "INR");
        resp.put("sandboxMode", sandbox);
        resp.put("keyId", sandbox ? "rzp_test_sandbox_demo" : razorpayKeyId);
        if (sandbox) {
            String demoPayId = "pay_sbx_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
            resp.put("sandboxSuggestedPaymentId", demoPayId);
            resp.put("sandboxTestSignature", HmacUtil.hmacSha256Hex(orderId + "|" + demoPayId, secret));
        }
        return resp;
    }

    @Override
    @Transactional
    public Map<String, Object> verifyRazorpayPayment(VerifyPaymentRequest req) {
        Payment pay = payRepo.findById(req.paymentId()).orElseThrow(() -> AppException.notFound("Payment not found"));
        FeeInvoice inv = invRepo.findById(pay.getInvoiceId()).orElseThrow();
        Student s = studentRepo.findById(inv.getStudentId()).orElseThrow();
        tenant.assertStudentAccess(s);

        PaymentTransaction tx = ptxRepo.findByGatewayOrderId(req.gatewayOrderId())
                .orElseThrow(() -> AppException.notFound("Gateway order not found"));
        if (!tx.getPaymentId().equals(pay.getId())) {
            throw AppException.badRequest("Gateway order does not match payment record");
        }
        String secret = resolveGatewaySecret();
        String expectedSig = HmacUtil.hmacSha256Hex(req.gatewayOrderId() + "|" + req.gatewayPaymentId(), secret);
        if (!HmacUtil.constantTimeEquals(expectedSig, req.gatewaySignature())) {
            tx.setGatewayStatus("SIGNATURE_FAILED");
            ptxRepo.save(tx);
            pay.setStatus("FAILED");
            payRepo.save(pay);
            throw AppException.badRequest("Payment signature verification failed — payment was NOT accepted");
        }

        tx.setGatewayPaymentId(req.gatewayPaymentId());
        tx.setGatewaySignature(req.gatewaySignature());
        tx.setSignatureVerified(true);
        tx.setGatewayStatus("VERIFIED_PAID");
        ptxRepo.save(tx);

        pay.setStatus("SUCCESS");
        pay.setPaidAt(Instant.now());
        pay.setRemarks("Verified HMAC-SHA256 gateway payment");
        payRepo.save(pay);

        settleInvoice(inv, pay.getAmount());
        tenant.audit(inv.getSchoolId(), "PAYMENT_VERIFIED", "Payment", pay.getId(),
                "Verified payment " + pay.getReceiptNumber() + " for invoice " + inv.getInvoiceNumber());
        return Map.of("payment", pay, "transaction", tx, "invoice", inv);
    }

    @Override
    @Transactional
    public Payment recordOfflinePayment(OfflinePaymentRequest req) {
        FeeInvoice inv = invRepo.findById(req.invoiceId()).orElseThrow(() -> AppException.notFound("Invoice not found"));
        tenant.assertSchoolMatch(inv.getSchoolId());
        if (req.amount().compareTo(inv.getBalanceAmount()) > 0) {
            throw AppException.badRequest("Amount exceeds remaining invoice balance");
        }
        Payment pay = payRepo.save(Payment.builder()
                .schoolId(inv.getSchoolId()).invoiceId(inv.getId()).studentId(inv.getStudentId())
                .receiptNumber("RCPT-" + System.currentTimeMillis() % 10000000)
                .amount(req.amount()).paymentMethod(req.paymentMethod().toUpperCase())
                .status("SUCCESS").paidByUserId(tenant.current().getId())
                .remarks(req.remarks() != null ? req.remarks() : "Counter collection").build());
        settleInvoice(inv, req.amount());
        tenant.audit(inv.getSchoolId(), "OFFLINE_PAYMENT", "Payment", pay.getId(), "Collected " + req.amount());
        return pay;
    }

    private void settleInvoice(FeeInvoice inv, BigDecimal paid) {
        BigDecimal newPaid = inv.getPaidAmount().add(paid);
        BigDecimal net = inv.getTotalAmount().subtract(inv.getDiscountAmount()).add(inv.getLateFee());
        BigDecimal newBal = net.subtract(newPaid).max(BigDecimal.ZERO);
        inv.setPaidAmount(newPaid);
        inv.setBalanceAmount(newBal);
        inv.setStatus(newBal.compareTo(BigDecimal.ZERO) == 0 ? "PAID" : "PARTIALLY_PAID");
        invRepo.save(inv);

        notifRepo.save(Notification.builder()
                .schoolId(inv.getSchoolId()).targetRole("PARENT")
                .title("Fee Payment Confirmed")
                .message("Payment of INR " + paid + " applied to invoice " + inv.getInvoiceNumber())
                .channel("IN_APP").deliveryStatus("IN_APP_DELIVERED").build());
    }

    @Override
    public List<Payment> listPayments(Long studentId) {
        UserPrincipal p = tenant.current();
        if ("STUDENT".equals(p.getRoleCode())) {
            return payRepo.findByStudentIdOrderByPaidAtDesc(tenant.getOwnStudentOrThrow(p.getId()).getId());
        }
        if ("PARENT".equals(p.getRoleCode())) {
            return tenant.getLinkedChildIds(p.getId()).stream()
                    .flatMap(cid -> payRepo.findByStudentIdOrderByPaidAtDesc(cid).stream()).toList();
        }
        return studentId != null ? payRepo.findByStudentIdOrderByPaidAtDesc(studentId)
                : payRepo.findBySchoolIdOrderByPaidAtDesc(p.getSchoolId());
    }

    @Override
    public byte[] feeReceiptPdf(Long paymentId) {
        Payment pay = payRepo.findById(paymentId).orElseThrow(() -> AppException.notFound("Payment not found"));
        Student stu = studentRepo.findById(pay.getStudentId()).orElseThrow();
        tenant.assertStudentAccess(stu);
        FeeInvoice inv = invRepo.findById(pay.getInvoiceId()).orElseThrow();
        School school = schoolRepo.findById(pay.getSchoolId()).orElse(null);
        PaymentTransaction tx = ptxRepo.findByPaymentId(paymentId).stream().findFirst().orElse(null);
        return PdfReportUtil.generateFeeReceipt(school, stu, inv, pay, tx);
    }

    @Override public List<Refund> listRefunds() { return refundRepo.findBySchoolIdOrderByCreatedAtDesc(tenant.current().getSchoolId()); }
    @Override @Transactional public Refund requestRefund(Long paymentId, BigDecimal amount, String reason) {
        Payment pay = payRepo.findById(paymentId).orElseThrow(() -> AppException.notFound("Payment not found"));
        tenant.assertSchoolMatch(pay.getSchoolId());
        return refundRepo.save(Refund.builder().schoolId(pay.getSchoolId()).paymentId(paymentId).amount(amount).reason(reason).status("REQUESTED").build());
    }
    @Override @Transactional public Refund approveRefund(Long refundId, String status) {
        Refund r = refundRepo.findById(refundId).orElseThrow(() -> AppException.notFound("Refund not found"));
        tenant.assertSchoolMatch(r.getSchoolId());
        r.setStatus(status.toUpperCase());
        r.setApprovedBy(tenant.current().getId());
        r.setProcessedAt(Instant.now());
        return refundRepo.save(r);
    }

    @Override public List<SchoolExpense> listExpenses() { return expRepo.findBySchoolIdOrderByExpenseDateDesc(tenant.current().getSchoolId()); }
    @Override @Transactional public SchoolExpense createExpense(SchoolExpense exp) {
        exp.setSchoolId(tenant.current().getSchoolId());
        exp.setRecordedBy(tenant.current().getId());
        return expRepo.save(exp);
    }

    @Override
    public List<Homework> listHomework(Long sectionId) {
        UserPrincipal p = tenant.current();
        if ("STUDENT".equals(p.getRoleCode())) {
            return hwRepo.findBySectionIdOrderByDueDateDesc(tenant.getOwnStudentOrThrow(p.getId()).getCurrentSectionId());
        }
        if ("PARENT".equals(p.getRoleCode())) {
            return tenant.getLinkedChildIds(p.getId()).stream()
                    .map(id -> studentRepo.findById(id).orElse(null)).filter(Objects::nonNull)
                    .flatMap(s -> hwRepo.findBySectionIdOrderByDueDateDesc(s.getCurrentSectionId()).stream()).toList();
        }
        return sectionId != null ? hwRepo.findBySectionIdOrderByDueDateDesc(sectionId)
                : hwRepo.findBySchoolIdOrderByDueDateDesc(p.getSchoolId());
    }

    @Override
    @Transactional
    public Homework createHomework(Homework hw) {
        UserPrincipal p = tenant.current();
        hw.setSchoolId(p.getSchoolId());
        if (hw.getTeacherId() == null) {
            hw.setTeacherId(teacherRepo.findByUserId(p.getId()).map(Teacher::getId).orElse(1L));
        }
        Homework saved = hwRepo.save(hw);
        notifRepo.save(Notification.builder().schoolId(p.getSchoolId()).targetRole("STUDENT")
                .title("New Homework: " + saved.getTitle())
                .message("Due on " + saved.getDueDate() + ": " + saved.getInstructions())
                .channel("IN_APP").deliveryStatus("IN_APP_DELIVERED").build());
        return saved;
    }

    @Override
    public List<Assignment> listAssignments(Long sectionId) {
        UserPrincipal p = tenant.current();
        if ("STUDENT".equals(p.getRoleCode())) {
            return assignRepo.findBySectionIdOrderByDueDateDesc(tenant.getOwnStudentOrThrow(p.getId()).getCurrentSectionId());
        }
        return sectionId != null ? assignRepo.findBySectionIdOrderByDueDateDesc(sectionId)
                : assignRepo.findBySchoolIdOrderByDueDateDesc(p.getSchoolId());
    }

    @Override
    @Transactional
    public Assignment createAssignment(Assignment a) {
        UserPrincipal p = tenant.current();
        a.setSchoolId(p.getSchoolId());
        if (a.getTeacherId() == null) a.setTeacherId(teacherRepo.findByUserId(p.getId()).map(Teacher::getId).orElse(1L));
        return assignRepo.save(a);
    }

    @Override
    public List<AssignmentSubmission> listSubmissions(Long assignmentId) {
        UserPrincipal p = tenant.current();
        Assignment a = assignRepo.findById(assignmentId).orElseThrow(() -> AppException.notFound("Assignment not found"));
        tenant.assertSchoolMatch(a.getSchoolId());
        if ("STUDENT".equals(p.getRoleCode())) {
            Student own = tenant.getOwnStudentOrThrow(p.getId());
            return subRepo.findByAssignmentIdAndStudentId(assignmentId, own.getId()).map(List::of).orElse(List.of());
        }
        return subRepo.findByAssignmentId(assignmentId);
    }

    @Override
    @Transactional
    public AssignmentSubmission submitAssignment(Long assignmentId, String submissionText, MultipartFile file) {
        UserPrincipal p = tenant.current();
        Assignment a = assignRepo.findById(assignmentId).orElseThrow(() -> AppException.notFound("Assignment not found"));
        tenant.assertSchoolMatch(a.getSchoolId());
        Student stu = tenant.getOwnStudentOrThrow(p.getId());
        String path = (file != null && !file.isEmpty()) ? fileValidator.storeValidatedFile(file, "submissions/" + assignmentId) : null;
        AssignmentSubmission sub = subRepo.findByAssignmentIdAndStudentId(assignmentId, stu.getId())
                .orElseGet(() -> AssignmentSubmission.builder().assignmentId(assignmentId).studentId(stu.getId()).build());
        sub.setSubmissionText(submissionText);
        if (path != null) {
            sub.setFileName(file.getOriginalFilename());
            sub.setFilePath(path);
        }
        sub.setLateSubmission(Instant.now().isAfter(a.getDueDate()));
        sub.setStatus(sub.isLateSubmission() ? "LATE_SUBMITTED" : "SUBMITTED");
        sub.setSubmittedAt(Instant.now());
        return subRepo.save(sub);
    }

    @Override
    @Transactional
    public AssignmentSubmission gradeSubmission(Long submissionId, Double marksAwarded, String feedback) {
        AssignmentSubmission sub = subRepo.findById(submissionId).orElseThrow(() -> AppException.notFound("Submission not found"));
        sub.setMarksAwarded(marksAwarded);
        sub.setFeedback(feedback);
        sub.setStatus("GRADED");
        return subRepo.save(sub);
    }

    @Override
    public List<StudyMaterial> listStudyMaterials(Long classRoomId) {
        UserPrincipal p = tenant.current();
        if ("STUDENT".equals(p.getRoleCode())) {
            return smRepo.findByClassRoomIdOrderByCreatedAtDesc(tenant.getOwnStudentOrThrow(p.getId()).getCurrentClassId());
        }
        return classRoomId != null ? smRepo.findByClassRoomIdOrderByCreatedAtDesc(classRoomId)
                : smRepo.findBySchoolIdOrderByCreatedAtDesc(p.getSchoolId());
    }

    @Override
    @Transactional
    public StudyMaterial createStudyMaterial(Long classRoomId, Long subjectId, String chapterName, String title,
                                             String materialType, String externalUrl, String description, MultipartFile file) {
        UserPrincipal p = tenant.current();
        String path = (file != null && !file.isEmpty()) ? fileValidator.storeValidatedFile(file, "lms/" + p.getSchoolId()) : null;
        return smRepo.save(StudyMaterial.builder()
                .schoolId(p.getSchoolId()).classRoomId(classRoomId).subjectId(subjectId)
                .teacherId(teacherRepo.findByUserId(p.getId()).map(Teacher::getId).orElse(1L))
                .chapterName(chapterName).title(title)
                .materialType(materialType != null ? materialType : "NOTES")
                .filePath(path).externalUrl(externalUrl).description(description).build());
    }

    @Override public List<BookCategory> listBookCategories() { return bcRepo.findBySchoolIdOrderByNameAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public BookCategory createBookCategory(BookCategory bc) { bc.setSchoolId(tenant.current().getSchoolId()); return bcRepo.save(bc); }

    @Override public List<LibraryBook> listBooks() { return bookRepo.findBySchoolIdOrderByTitleAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public LibraryBook createBook(LibraryBook book) {
        Long sid = tenant.current().getSchoolId();
        if (bookRepo.existsBySchoolIdAndIsbn(sid, book.getIsbn().trim())) throw AppException.conflict("ISBN already exists");
        book.setSchoolId(sid);
        book.setAvailableCopies(book.getTotalCopies());
        book.setStatus(book.getAvailableCopies() > 0 ? "AVAILABLE" : "OUT_OF_STOCK");
        return bookRepo.save(book);
    }

    @Override
    public List<BookIssue> listBookIssues() {
        UserPrincipal p = tenant.current();
        if ("STUDENT".equals(p.getRoleCode()) || "TEACHER".equals(p.getRoleCode())) {
            return issueRepo.findByBorrowerUserIdOrderByIssueDateDesc(p.getId());
        }
        return issueRepo.findBySchoolIdOrderByIssueDateDesc(p.getSchoolId());
    }

    @Override
    @Transactional
    public BookIssue issueBook(Long bookId, Long borrowerUserId, int days) {
        LibraryBook book = bookRepo.findById(bookId).orElseThrow(() -> AppException.notFound("Book not found"));
        tenant.assertSchoolMatch(book.getSchoolId());
        if (book.getAvailableCopies() <= 0) {
            throw AppException.conflict("No copies available to issue for book: " + book.getTitle());
        }
        User borrower = userRepo.findById(borrowerUserId).orElseThrow(() -> AppException.notFound("Borrower user not found"));
        tenant.assertSchoolMatch(borrower.getSchoolId());
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        book.setStatus(book.getAvailableCopies() > 0 ? "AVAILABLE" : "OUT_OF_STOCK");
        bookRepo.save(book);
        return issueRepo.save(BookIssue.builder()
                .schoolId(book.getSchoolId()).bookId(bookId).borrowerUserId(borrower.getId())
                .borrowerName(borrower.getFullName()).borrowerRole(borrower.getPrimaryRoleCode())
                .issueDate(LocalDate.now()).dueDate(LocalDate.now().plusDays(days > 0 ? days : 14))
                .status("ISSUED").build());
    }

    @Override
    @Transactional
    public BookIssue returnBook(Long issueId, String conditionNote) {
        BookIssue issue = issueRepo.findById(issueId).orElseThrow(() -> AppException.notFound("Issue record not found"));
        tenant.assertSchoolMatch(issue.getSchoolId());
        if ("RETURNED".equalsIgnoreCase(issue.getStatus())) throw AppException.conflict("Book already returned");
        LocalDate today = LocalDate.now();
        issue.setReturnDate(today);
        long lateDays = ChronoUnit.DAYS.between(issue.getDueDate(), today);
        BigDecimal rate = settingRepo.findBySchoolIdAndSettingKey(issue.getSchoolId(), "LIBRARY_FINE_PER_DAY")
                .map(s -> new BigDecimal(s.getSettingValue())).orElse(BigDecimal.valueOf(5));
        issue.setOverdueFine(lateDays > 0 ? rate.multiply(BigDecimal.valueOf(lateDays)) : BigDecimal.ZERO);
        issue.setConditionNote(conditionNote);
        boolean lostOrDamaged = conditionNote != null && (conditionNote.toUpperCase().contains("LOST") || conditionNote.toUpperCase().contains("DAMAGED"));
        issue.setStatus(lostOrDamaged ? conditionNote.toUpperCase() : "RETURNED");
        if (!lostOrDamaged) {
            LibraryBook book = bookRepo.findById(issue.getBookId()).orElseThrow();
            book.setAvailableCopies(Math.min(book.getTotalCopies(), book.getAvailableCopies() + 1));
            book.setStatus("AVAILABLE");
            bookRepo.save(book);
        }
        return issueRepo.save(issue);
    }

    @Override
    @Transactional
    public BookIssue renewBook(Long issueId, int extraDays) {
        BookIssue issue = issueRepo.findById(issueId).orElseThrow(() -> AppException.notFound("Issue record not found"));
        tenant.assertSchoolMatch(issue.getSchoolId());
        issue.setDueDate(issue.getDueDate().plusDays(extraDays > 0 ? extraDays : 7));
        issue.setStatus("RENEWED");
        return issueRepo.save(issue);
    }

    @Override public List<BookReservation> listReservations() { return resRepo.findBySchoolIdOrderByReservedAtDesc(tenant.current().getSchoolId()); }
    @Override @Transactional public BookReservation reserveBook(Long bookId) {
        LibraryBook book = bookRepo.findById(bookId).orElseThrow(() -> AppException.notFound("Book not found"));
        tenant.assertSchoolMatch(book.getSchoolId());
        return resRepo.save(BookReservation.builder().schoolId(book.getSchoolId()).bookId(bookId).userId(tenant.current().getId()).status("ACTIVE").build());
    }
}
