package com.scholario.controller;

import com.scholario.dto.ApiResponse;
import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import com.scholario.service.FeePaymentService;
import com.scholario.service.LibraryService;
import com.scholario.service.LmsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class FinanceLmsLibraryController {

    private final FeePaymentService feeService;
    private final LmsService lmsService;
    private final LibraryService libraryService;

    @GetMapping("/fees/categories")
    public ApiResponse<List<FeeCategory>> feeCategories() { return ApiResponse.ok(feeService.listFeeCategories()); }

    @PostMapping("/fees/categories")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<FeeCategory> createFeeCat(@RequestBody FeeCategory fc) { return ApiResponse.ok(feeService.createFeeCategory(fc)); }

    @GetMapping("/fees/structures")
    public ApiResponse<List<FeeStructure>> feeStructures() { return ApiResponse.ok(feeService.listFeeStructures()); }

    @PostMapping("/fees/structures")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<FeeStructure> createFeeStruct(@RequestBody FeeStructure fs) { return ApiResponse.ok(feeService.createFeeStructure(fs)); }

    @GetMapping("/fees/discounts")
    public ApiResponse<List<Discount>> discounts() { return ApiResponse.ok(feeService.listDiscounts()); }

    @PostMapping("/fees/discounts")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<Discount> createDiscount(@RequestBody Discount d) { return ApiResponse.ok(feeService.createDiscount(d)); }

    @GetMapping("/fees/scholarships")
    public ApiResponse<List<Scholarship>> scholarships() { return ApiResponse.ok(feeService.listScholarships()); }

    @PostMapping("/fees/scholarships")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<Scholarship> createScholarship(@RequestBody Scholarship s) { return ApiResponse.ok(feeService.createScholarship(s)); }

    @GetMapping("/fees/invoices")
    public ApiResponse<List<FeeInvoice>> invoices(@RequestParam(required = false) Long studentId) {
        return ApiResponse.ok(feeService.listInvoices(studentId));
    }

    @PostMapping("/fees/invoices")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<FeeInvoice> createInvoice(@RequestBody FeeInvoice inv) { return ApiResponse.ok(feeService.createInvoice(inv)); }

    @PostMapping("/fees/invoices/generate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<FeeInvoice> generateInvoice(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok("Invoice generated", feeService.generateClassInvoice(
                Long.valueOf(body.get("studentId").toString()),
                body.get("title") != null ? body.get("title").toString() : "Term Fee Invoice",
                body.get("installmentLabel") != null ? body.get("installmentLabel").toString() : "TERM-1",
                body.get("discountAmount") != null ? new BigDecimal(body.get("discountAmount").toString()) : BigDecimal.ZERO));
    }

    @PostMapping("/fees/payments/create-order")
    public ApiResponse<Map<String, Object>> createOrder(@Valid @RequestBody CreateOrderRequest req) {
        return ApiResponse.ok(feeService.createPaymentOrder(req));
    }

    @PostMapping("/fees/payments/verify")
    public ApiResponse<Map<String, Object>> verifyPayment(@Valid @RequestBody VerifyPaymentRequest req) {
        return ApiResponse.ok("Payment verified and recorded", feeService.verifyRazorpayPayment(req));
    }

    @PostMapping("/fees/payments/offline")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<Payment> offlinePay(@Valid @RequestBody OfflinePaymentRequest req) {
        return ApiResponse.ok("Payment recorded", feeService.recordOfflinePayment(req));
    }

    @GetMapping("/fees/payments")
    public ApiResponse<List<Payment>> payments(@RequestParam(required = false) Long studentId) {
        return ApiResponse.ok(feeService.listPayments(studentId));
    }

    @GetMapping("/fees/payments/{id}/receipt/pdf")
    public ResponseEntity<byte[]> receiptPdf(@PathVariable Long id) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=fee-receipt-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(feeService.feeReceiptPdf(id));
    }

    @GetMapping("/fees/refunds")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<List<Refund>> refunds() { return ApiResponse.ok(feeService.listRefunds()); }

    @PostMapping("/fees/refunds")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<Refund> reqRefund(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(feeService.requestRefund(
                Long.valueOf(body.get("paymentId").toString()),
                new BigDecimal(body.get("amount").toString()),
                String.valueOf(body.get("reason"))));
    }

    @PatchMapping("/fees/refunds/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<Refund> approveRefund(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ApiResponse.ok(feeService.approveRefund(id, body.getOrDefault("status", "APPROVED")));
    }

    @GetMapping("/fees/expenses")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<List<SchoolExpense>> expenses() { return ApiResponse.ok(feeService.listExpenses()); }

    @PostMapping("/fees/expenses")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<SchoolExpense> createExpense(@RequestBody SchoolExpense exp) { return ApiResponse.ok(feeService.createExpense(exp)); }

    @GetMapping("/homework")
    public ApiResponse<List<Homework>> homework(@RequestParam(required = false) Long sectionId) {
        return ApiResponse.ok(lmsService.listHomework(sectionId));
    }

    @PostMapping("/homework")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<Homework> createHomework(@RequestBody Homework hw) { return ApiResponse.ok(lmsService.createHomework(hw)); }

    @GetMapping("/assignments")
    public ApiResponse<List<Assignment>> assignments(@RequestParam(required = false) Long sectionId) {
        return ApiResponse.ok(lmsService.listAssignments(sectionId));
    }

    @PostMapping("/assignments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<Assignment> createAssignment(@RequestBody Assignment a) { return ApiResponse.ok(lmsService.createAssignment(a)); }

    @GetMapping("/assignments/{id}/submissions")
    public ApiResponse<List<AssignmentSubmission>> submissions(@PathVariable Long id) {
        return ApiResponse.ok(lmsService.listSubmissions(id));
    }

    @PostMapping("/assignments/{id}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<AssignmentSubmission> submitAssignment(@PathVariable Long id,
                                                              @RequestParam(required = false) String submissionText,
                                                              @RequestParam(required = false) MultipartFile file) {
        return ApiResponse.ok("Assignment submitted", lmsService.submitAssignment(id, submissionText, file));
    }

    @PatchMapping("/assignments/submissions/{id}/grade")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<AssignmentSubmission> gradeSubmission(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(lmsService.gradeSubmission(id,
                Double.valueOf(body.get("marksAwarded").toString()),
                body.get("feedback") != null ? body.get("feedback").toString() : ""));
    }

    @GetMapping("/lms/materials")
    public ApiResponse<List<StudyMaterial>> materials(@RequestParam(required = false) Long classRoomId) {
        return ApiResponse.ok(lmsService.listStudyMaterials(classRoomId));
    }

    @PostMapping("/lms/materials")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<StudyMaterial> uploadMaterial(@RequestParam Long classRoomId,
                                                     @RequestParam Long subjectId,
                                                     @RequestParam String chapterName,
                                                     @RequestParam String title,
                                                     @RequestParam(required = false) String materialType,
                                                     @RequestParam(required = false) String externalUrl,
                                                     @RequestParam(required = false) String description,
                                                     @RequestParam(required = false) MultipartFile file) {
        return ApiResponse.ok(lmsService.createStudyMaterial(classRoomId, subjectId, chapterName, title, materialType, externalUrl, description, file));
    }

    @GetMapping("/library/categories")
    public ApiResponse<List<BookCategory>> bookCategories() { return ApiResponse.ok(libraryService.listBookCategories()); }

    @PostMapping("/library/categories")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','LIBRARIAN')")
    public ApiResponse<BookCategory> createBookCat(@RequestBody BookCategory bc) { return ApiResponse.ok(libraryService.createBookCategory(bc)); }

    @GetMapping("/library/books")
    public ApiResponse<List<LibraryBook>> books() { return ApiResponse.ok(libraryService.listBooks()); }

    @PostMapping("/library/books")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','LIBRARIAN')")
    public ApiResponse<LibraryBook> createBook(@RequestBody LibraryBook b) { return ApiResponse.ok(libraryService.createBook(b)); }

    @GetMapping("/library/issues")
    public ApiResponse<List<BookIssue>> issues() { return ApiResponse.ok(libraryService.listBookIssues()); }

    @PostMapping("/library/issue")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','LIBRARIAN')")
    public ApiResponse<BookIssue> issueBook(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok("Book issued", libraryService.issueBook(
                Long.valueOf(body.get("bookId").toString()),
                Long.valueOf(body.get("borrowerUserId").toString()),
                body.get("days") != null ? Integer.parseInt(body.get("days").toString()) : 14));
    }

    @PostMapping("/library/return/{issueId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','LIBRARIAN')")
    public ApiResponse<BookIssue> returnBook(@PathVariable Long issueId, @RequestBody(required = false) Map<String, String> body) {
        return ApiResponse.ok("Book returned", libraryService.returnBook(issueId, body != null ? body.get("conditionNote") : null));
    }

    @PostMapping("/library/renew/{issueId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','LIBRARIAN')")
    public ApiResponse<BookIssue> renewBook(@PathVariable Long issueId) {
        return ApiResponse.ok(libraryService.renewBook(issueId, 7));
    }

    @GetMapping("/library/reservations")
    public ApiResponse<List<BookReservation>> reservations() { return ApiResponse.ok(libraryService.listReservations()); }

    @PostMapping("/library/reserve")
    public ApiResponse<BookReservation> reserveBook(@RequestBody Map<String, Long> body) {
        return ApiResponse.ok(libraryService.reserveBook(body.get("bookId")));
    }
}
