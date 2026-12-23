package com.college.erp.repository;

import com.college.erp.entity.FeeReceipt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FeeReceiptRepository extends JpaRepository<FeeReceipt, Long> {

    Optional<FeeReceipt> findByReceiptNumber(String receiptNumber);

    Optional<FeeReceipt> findByPaymentId(Long paymentId);

    boolean existsByReceiptNumber(String receiptNumber);

    boolean existsByPaymentId(Long paymentId);
}