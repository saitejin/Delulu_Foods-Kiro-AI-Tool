package com.delulufoods.payment.repository;

import com.delulufoods.payment.entity.PaymentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {

    List<PaymentTransaction> findByOrderIdOrderByCreatedAtDesc(Long orderId);

    List<PaymentTransaction> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    Optional<PaymentTransaction> findByTransactionId(String transactionId);

    Optional<PaymentTransaction> findByGatewayTransactionRef(String ref);
}
