package com.college.erp.controller;

import com.college.erp.dto.PaymentResponse;
import com.college.erp.entity.PaymentMethod;
import com.college.erp.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // =========================================================
    // CREATE PAYMENT
    // ADMIN ONLY
    // =========================================================

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PaymentResponse> createPayment(
            @RequestParam Long studentFeeId,
            @RequestParam BigDecimal amount,
            @RequestParam PaymentMethod paymentMethod,
            @RequestParam(required = false) String transactionId,
            @RequestParam(required = false) String remarks) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.createPayment(
                        studentFeeId,
                        amount,
                        paymentMethod,
                        transactionId,
                        remarks));
    }

    // =========================================================
    // GET PAYMENTS
    //
    // ADMIN → ALL PAYMENTS
    // STUDENT → OWN PAYMENTS ONLY
    // =========================================================

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<List<PaymentResponse>> getAllPayments(
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_ADMIN"));

        if (isAdmin) {

            return ResponseEntity.ok(
                    paymentService.getAllPayments());
        }

        return ResponseEntity.ok(
                paymentService.getPaymentsByLoggedInStudent(
                        authentication));
    }

    // =========================================================
    // GET PAYMENT BY ID
    //
    // ADMIN → ANY PAYMENT
    // STUDENT → OWN PAYMENT ONLY
    // =========================================================

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<PaymentResponse> getPaymentById(
            @PathVariable Long id,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_ADMIN"));

        if (isAdmin) {

            return ResponseEntity.ok(
                    paymentService.getPaymentById(id));
        }

        return ResponseEntity.ok(
                paymentService.getPaymentById(
                        id,
                        authentication));
    }

    // =========================================================
    // GET PAYMENTS BY STUDENT FEE
    //
    // ADMIN → ANY STUDENT FEE
    // STUDENT → OWN STUDENT FEE ONLY
    // =========================================================

    @GetMapping("/student-fee/{studentFeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByStudentFee(
            @PathVariable Long studentFeeId,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_ADMIN"));

        if (isAdmin) {

            return ResponseEntity.ok(
                    paymentService.getPaymentsByStudentFee(
                            studentFeeId));
        }

        return ResponseEntity.ok(
                paymentService.getPaymentsByStudentFee(
                        studentFeeId,
                        authentication));
    }
}