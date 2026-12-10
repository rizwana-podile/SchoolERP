package com.scholario.service.impl;

import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import com.scholario.security.TenantAccessHelper;
import com.scholario.security.UserPrincipal;
import com.scholario.util.HmacUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FeePaymentServiceTest {

    @Mock private FeeCategoryRepository fcRepo;
    @Mock private FeeStructureRepository fsRepo;
    @Mock private DiscountRepository discRepo;
    @Mock private ScholarshipRepository scholRepo;
    @Mock private FeeInvoiceRepository invRepo;
    @Mock private PaymentRepository payRepo;
    @Mock private PaymentTransactionRepository ptxRepo;
    @Mock private RefundRepository refundRepo;
    @Mock private SchoolExpenseRepository expRepo;
    @Mock private StudentRepository studentRepo;
    @Mock private AcademicYearRepository ayRepo;
    @Mock private SchoolRepository schoolRepo;
    @Mock private NotificationRepository notifRepo;
    @Mock private TenantAccessHelper tenant;

    @InjectMocks
    private FeePaymentServiceImpl service;

    @Test
    void rejectsForgedSignatureAndMarksPaymentFailed() {
        ReflectionTestUtils.setField(service, "sandboxSecret", "test-hmac-secret-unit");
        Payment pay = Payment.builder().id(10L).invoiceId(1L).amount(BigDecimal.valueOf(2000)).status("INITIATED").build();
        FeeInvoice inv = FeeInvoice.builder().id(1L).studentId(1L).schoolId(1L).totalAmount(BigDecimal.valueOf(5000))
                .paidAmount(BigDecimal.ZERO).balanceAmount(BigDecimal.valueOf(5000)).build();
        PaymentTransaction tx = PaymentTransaction.builder().id(20L).paymentId(10L).gatewayOrderId("order_1").build();

        when(payRepo.findById(10L)).thenReturn(Optional.of(pay));
        when(invRepo.findById(1L)).thenReturn(Optional.of(inv));
        when(studentRepo.findById(1L)).thenReturn(Optional.of(Student.builder().id(1L).schoolId(1L).build()));
        when(ptxRepo.findByGatewayOrderId("order_1")).thenReturn(Optional.of(tx));

        VerifyPaymentRequest req = new VerifyPaymentRequest(10L, "order_1", "pay_1", "forged_signature");
        assertThrows(AppException.class, () -> service.verifyRazorpayPayment(req));
        assertEquals("FAILED", pay.getStatus());
        assertEquals("SIGNATURE_FAILED", tx.getGatewayStatus());
    }

    @Test
    void acceptsValidHmacSignatureAndUpdatesInvoiceBalance() {
        ReflectionTestUtils.setField(service, "sandboxSecret", "test-hmac-secret-unit");

        Payment pay = Payment.builder().id(11L).invoiceId(2L).studentId(1L).schoolId(1L)
                .receiptNumber("RCPT-11").amount(BigDecimal.valueOf(3000)).status("INITIATED").build();
        FeeInvoice inv = FeeInvoice.builder().id(2L).studentId(1L).schoolId(1L).invoiceNumber("INV-2")
                .totalAmount(BigDecimal.valueOf(5000)).discountAmount(BigDecimal.ZERO)
                .paidAmount(BigDecimal.ZERO).balanceAmount(BigDecimal.valueOf(5000)).status("PENDING").build();
        PaymentTransaction tx = PaymentTransaction.builder().id(21L).paymentId(11L).gatewayOrderId("order_2").build();

        when(payRepo.findById(11L)).thenReturn(Optional.of(pay));
        when(invRepo.findById(2L)).thenReturn(Optional.of(inv));
        when(studentRepo.findById(1L)).thenReturn(Optional.of(Student.builder().id(1L).userId(5L).schoolId(1L).build()));
        when(ptxRepo.findByGatewayOrderId("order_2")).thenReturn(Optional.of(tx));
        when(invRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        when(payRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        when(ptxRepo.save(any())).thenAnswer(i -> i.getArgument(0));

        String validSig = HmacUtil.hmacSha256Hex("order_2|pay_2", "test-hmac-secret-unit");
        Map<String, Object> out = service.verifyRazorpayPayment(new VerifyPaymentRequest(11L, "order_2", "pay_2", validSig));

        assertEquals("SUCCESS", ((Payment) out.get("payment")).getStatus());
        assertEquals("PARTIALLY_PAID", ((FeeInvoice) out.get("invoice")).getStatus());
        assertEquals(0, BigDecimal.valueOf(2000).compareTo(inv.getBalanceAmount()));
    }
}
