package com.scholario.service;

import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface FeePaymentService {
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
}
