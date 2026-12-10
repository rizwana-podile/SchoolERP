package com.scholario.repository;

import com.scholario.entity.PaymentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    List<PaymentTransaction> findByPaymentId(Long paymentId);
    Optional<PaymentTransaction> findByGatewayOrderId(String gatewayOrderId);
}
