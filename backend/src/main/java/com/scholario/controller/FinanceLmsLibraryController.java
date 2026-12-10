package com.scholario.controller;

import com.scholario.dto.ApiResponse;
import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import com.scholario.service.FinanceLmsLibraryService;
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

    private final FinanceLmsLibraryService service;

    @GetMapping("/fees/categories")
    public ApiResponse<List<FeeCategory>> feeCategories() { return ApiResponse.ok(service.listFeeCategories()); }

    @PostMapping("/fees/categories")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<FeeCategory> createFeeCat(@RequestBody FeeCategory fc) { return ApiResponse.ok(service.createFeeCategory(fc)); }

    @GetMapping("/fees/structures")
    public ApiResponse<List<FeeStructure>> feeStructures() { return ApiResponse.ok(service.listFeeStructures()); }

    @PostMapping("/fees/structures")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<FeeStructure> createFeeStruct(@RequestBody FeeStructure fs) { return ApiResponse.ok(service.createFeeStructure(fs)); }

    @GetMapping("/fees/discounts")
    public ApiResponse<List<Discount>> discounts() { return ApiResponse.ok(service.listDiscounts()); }

    @PostMapping("/fees/discounts")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<Discount> createDiscount(@RequestBody Discount d) { return ApiResponse.ok(service.createDiscount(d)); }

    @GetMapping("/fees/scholarships")
    public ApiResponse<List<Scholarship>> scholarships() { return ApiResponse.ok(service.listScholarships()); }

    @PostMapping("/fees/scholarships")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<Scholarship> createScholarship(@RequestBody Scholarship s) { return ApiResponse.ok(service.createScholarship(s)); }

    @GetMapping("/fees/invoices")
    public ApiResponse<List<FeeInvoice>> invoices(@RequestParam(required = false) Long studentId) {
        return ApiResponse.ok(service.listInvoices(studentId));
    }

    @PostMapping("/fees/invoices")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<FeeInvoice> createInvoice(@RequestBody FeeInvoice inv) { return ApiResponse.ok(service.createInvoice(inv)); }

    @PostMapping("/fees/invoices/generate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<FeeInvoice> generateInvoice(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok("Invoice generated", service.generateClassInvoice(
                Long.valueOf(body.get("studentId").toString()),
                body.get("title") != null ? body.get("title").toString() : "Term Fee Invoice",
                body.get("installmentLabel") != null ? body.get("installmentLabel").toString() : "TERM-1",
                body.get("discountAmount") != null ? new BigDecimal(body.get("discountAmount").toString()) : BigDecimal.ZERO));
    }

    @PostMapping("/fees/payments/create-order")
    public ApiResponse<Map<String, Object>> createOrder(@Valid @RequestBody CreateOrderRequest req) {
        return ApiResponse.ok(service.createPaymentOrder(req));
    }

    @PostMapping("/fees/payments/verify")
    public ApiResponse<Map<String, Object>> verifyPayment(@Valid @RequestBody VerifyPaymentRequest req) {
        return ApiResponse.ok("Payment verified and recorded", service.verifyRazorpayPayment(req));
    }

    @PostMapping("/fees/payments/offline")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<Payment> offlinePay(@Valid @RequestBody OfflinePaymentRequest req) {
        return ApiResponse.ok("Payment recorded", service.recordOfflinePayment(req));
    }

    @GetMapping("/fees/payments")
    public ApiResponse<List<Payment>> payments(@RequestParam(required = false) Long studentId) {
        return ApiResponse.ok(service.listPayments(studentId));
    }

    @GetMapping("/fees/payments/{id}/receipt/pdf")
    public ResponseEntity<byte[]> receiptPdf(@PathVariable Long id) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=fee-receipt-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(service.feeReceiptPdf(id));
    }

    @GetMapping("/fees/refunds")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<List<Refund>> refunds() { return ApiResponse.ok(service.listRefunds()); }

    @PostMapping("/fees/refunds")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<Refund> reqRefund(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.requestRefund(
                Long.valueOf(body.get("paymentId").toString()),
                new BigDecimal(body.get("amount").toString()),
                String.valueOf(body.get("reason"))));
    }

    @PatchMapping("/fees/refunds/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<Refund> approveRefund(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ApiResponse.ok(service.approveRefund(id, body.getOrDefault("status", "APPROVED")));
    }

    @GetMapping("/fees/expenses")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<List<SchoolExpense>> expenses() { return ApiResponse.ok(service.listExpenses()); }

    @PostMapping("/fees/expenses")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','ACCOUNTANT')")
    public ApiResponse<SchoolExpense> createExpense(@RequestBody SchoolExpense exp) { return ApiResponse.ok(service.createExpense(exp)); }

    @GetMapping("/homework")
    public ApiResponse<List<Homework>> homework(@RequestParam(required = false) Long sectionId) {
        return ApiResponse.ok(service.listHomework(sectionId));
    }

    @PostMapping("/homework")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<Homework> createHomework(@RequestBody Homework hw) { return ApiResponse.ok(service.createHomework(hw)); }

    @GetMapping("/assignments")
    public ApiResponse<List<Assignment>> assignments(@RequestParam(required = false) Long sectionId) {
        return ApiResponse.ok(service.listAssignments(sectionId));
    }

    @PostMapping("/assignments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<Assignment> createAssignment(@RequestBody Assignment a) { return ApiResponse.ok(service.createAssignment(a)); }

    @GetMapping("/assignments/{id}/submissions")
    public ApiResponse<List<AssignmentSubmission>> submissions(@PathVariable Long id) {
        return ApiResponse.ok(service.listSubmissions(id));
    }

    @PostMapping("/assignments/{id}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<AssignmentSubmission> submitAssignment(@PathVariable Long id,
                                                              @RequestParam(required = false) String submissionText,
                                                              @RequestParam(required = false) MultipartFile file) {
        return ApiResponse.ok("Assignment submitted", service.submitAssignment(id, submissionText, file));
    }

    @PatchMapping("/assignments/submissions/{id}/grade")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<AssignmentSubmission> gradeSubmission(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.gradeSubmission(id,
                Double.valueOf(body.get("marksAwarded").toString()),
                body.get("feedback") != null ? body.get("feedback").toString() : ""));
    }

    @GetMapping("/lms/materials")
    public ApiResponse<List<StudyMaterial>> materials(@RequestParam(required = false) Long classRoomId) {
        return ApiResponse.ok(service.listStudyMaterials(classRoomId));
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
        return ApiResponse.ok(service.createStudyMaterial(classRoomId, subjectId, chapterName, title, materialType, externalUrl, description, file));
    }

    @GetMapping("/library/categories")
    public ApiResponse<List<BookCategory>> bookCategories() { return ApiResponse.ok(service.listBookCategories()); }

    @PostMapping("/library/categories")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','LIBRARIAN')")
    public ApiResponse<BookCategory> createBookCat(@RequestBody BookCategory bc) { return ApiResponse.ok(service.createBookCategory(bc)); }

    @GetMapping("/library/books")
    public ApiResponse<List<LibraryBook>> books() { return ApiResponse.ok(service.listBooks()); }

    @PostMapping("/library/books")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','LIBRARIAN')")
    public ApiResponse<LibraryBook> createBook(@RequestBody LibraryBook b) { return ApiResponse.ok(service.createBook(b)); }

    @GetMapping("/library/issues")
    public ApiResponse<List<BookIssue>> issues() { return ApiResponse.ok(service.listBookIssues()); }

    @PostMapping("/library/issue")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','LIBRARIAN')")
    public ApiResponse<BookIssue> issueBook(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok("Book issued", service.issueBook(
                Long.valueOf(body.get("bookId").toString()),
                Long.valueOf(body.get("borrowerUserId").toString()),
                body.get("days") != null ? Integer.parseInt(body.get("days").toString()) : 14));
    }

    @PostMapping("/library/return/{issueId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','LIBRARIAN')")
    public ApiResponse<BookIssue> returnBook(@PathVariable Long issueId, @RequestBody(required = false) Map<String, String> body) {
        return ApiResponse.ok("Book returned", service.returnBook(issueId, body != null ? body.get("conditionNote") : null));
    }

    @PostMapping("/library/renew/{issueId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','LIBRARIAN')")
    public ApiResponse<BookIssue> renewBook(@PathVariable Long issueId) {
        return ApiResponse.ok(service.renewBook(issueId, 7));
    }

    @GetMapping("/library/reservations")
    public ApiResponse<List<BookReservation>> reservations() { return ApiResponse.ok(service.listReservations()); }

    @PostMapping("/library/reserve")
    public ApiResponse<BookReservation> reserveBook(@RequestBody Map<String, Long> body) {
        return ApiResponse.ok(service.reserveBook(body.get("bookId")));
    }
}
