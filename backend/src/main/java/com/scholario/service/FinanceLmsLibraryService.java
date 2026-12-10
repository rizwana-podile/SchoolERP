package com.scholario.service;

import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface FinanceLmsLibraryService {
    List<FeeCategory> listFeeCategories();
    FeeCategory createFeeCategory(FeeCategory fc);
    List<FeeStructure> listFeeStructures();
    FeeStructure createFeeStructure(FeeStructure fs);
    List<Discount> listDiscounts();
    Discount createDiscount(Discount d);
    List<Scholarship> listScholarships();
    Scholarship createScholarship(Scholarship s);

    List<FeeInvoice> listInvoices(Long studentId);
    FeeInvoice createInvoice(FeeInvoice inv);
    FeeInvoice generateClassInvoice(Long studentId, String title, String installmentLabel, BigDecimal discountAmount);

    Map<String, Object> createPaymentOrder(CreateOrderRequest req);
    Map<String, Object> verifyRazorpayPayment(VerifyPaymentRequest req);
    Payment recordOfflinePayment(OfflinePaymentRequest req);
    List<Payment> listPayments(Long studentId);
    byte[] feeReceiptPdf(Long paymentId);

    List<Refund> listRefunds();
    Refund requestRefund(Long paymentId, BigDecimal amount, String reason);
    Refund approveRefund(Long refundId, String status);

    List<SchoolExpense> listExpenses();
    SchoolExpense createExpense(SchoolExpense exp);

    List<Homework> listHomework(Long sectionId);
    Homework createHomework(Homework hw);

    List<Assignment> listAssignments(Long sectionId);
    Assignment createAssignment(Assignment a);
    List<AssignmentSubmission> listSubmissions(Long assignmentId);
    AssignmentSubmission submitAssignment(Long assignmentId, String submissionText, MultipartFile file);
    AssignmentSubmission gradeSubmission(Long submissionId, Double marksAwarded, String feedback);

    List<StudyMaterial> listStudyMaterials(Long classRoomId);
    StudyMaterial createStudyMaterial(Long classRoomId, Long subjectId, String chapterName, String title,
                                      String materialType, String externalUrl, String description, MultipartFile file);

    List<BookCategory> listBookCategories();
    BookCategory createBookCategory(BookCategory bc);
    List<LibraryBook> listBooks();
    LibraryBook createBook(LibraryBook book);
    List<BookIssue> listBookIssues();
    BookIssue issueBook(Long bookId, Long borrowerUserId, int days);
    BookIssue returnBook(Long issueId, String conditionNote);
    BookIssue renewBook(Long issueId, int extraDays);
    List<BookReservation> listReservations();
    BookReservation reserveBook(Long bookId);
}
