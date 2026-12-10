package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "payment_transactions")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class PaymentTransaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "payment_id", nullable = false)
    private Long paymentId;

    @Builder.Default @Column(name = "gateway_name", nullable = false, length = 40)
    private String gatewayName = "RAZORPAY_SANDBOX";

    @Column(name = "gateway_order_id", length = 100)
    private String gatewayOrderId;

    @Column(name = "gateway_payment_id", length = 100)
    private String gatewayPaymentId;

    @Column(name = "gateway_signature")
    private String gatewaySignature;

    @Builder.Default @Column(name = "signature_verified", nullable = false)
    private boolean signatureVerified = false;

    @Builder.Default @Column(name = "sandbox_mode", nullable = false)
    private boolean sandboxMode = true;

    @Builder.Default @Column(name = "gateway_status", nullable = false, length = 40)
    private String gatewayStatus = "CREATED";

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @PrePersist void onCreate() { createdAt = Instant.now(); }
}
