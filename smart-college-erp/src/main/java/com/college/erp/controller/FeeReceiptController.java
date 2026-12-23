package com.college.erp.controller;

import com.college.erp.dto.FeeReceiptResponse;
import com.college.erp.service.FeeReceiptService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fee-receipts")
public class FeeReceiptController {

    private final FeeReceiptService feeReceiptService;

    public FeeReceiptController(FeeReceiptService feeReceiptService) {
        this.feeReceiptService = feeReceiptService;
    }

    // =========================================================
    // GENERATE RECEIPT
    // ADMIN ONLY
    // =========================================================

    @PostMapping("/payment/{paymentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FeeReceiptResponse> generateReceipt(
            @PathVariable Long paymentId) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(feeReceiptService.generateReceipt(paymentId));
    }

    // =========================================================
    // GET ALL RECEIPTS
    // ADMIN ONLY
    //
    // This endpoint returns all receipts, so students must
    // not have access to it.
    // =========================================================

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<FeeReceiptResponse>> getAllReceipts() {

        return ResponseEntity.ok(
                feeReceiptService.getAllReceipts());
    }

    // =========================================================
    // GET RECEIPT BY ID
    //
    // ADMIN  → Any receipt
    // STUDENT → Own receipt only
    // =========================================================

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<FeeReceiptResponse> getReceiptById(
            @PathVariable Long id,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_ADMIN"));

        if (isAdmin) {

            return ResponseEntity.ok(
                    feeReceiptService.getReceiptById(id));
        }

        return ResponseEntity.ok(
                feeReceiptService.getReceiptById(
                        id,
                        authentication));
    }

    // =========================================================
    // GET RECEIPT BY PAYMENT ID
    //
    // ADMIN  → Any receipt
    // STUDENT → Own receipt only
    // =========================================================

    @GetMapping("/payment/{paymentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<FeeReceiptResponse> getReceiptByPaymentId(
            @PathVariable Long paymentId,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_ADMIN"));

        if (isAdmin) {

            return ResponseEntity.ok(
                    feeReceiptService.getReceiptByPaymentId(
                            paymentId));
        }

        return ResponseEntity.ok(
                feeReceiptService.getReceiptByPaymentId(
                        paymentId,
                        authentication));
    }

    // =========================================================
    // GET RECEIPT BY RECEIPT NUMBER
    //
    // ADMIN  → Any receipt
    // STUDENT → Own receipt only
    // =========================================================

    @GetMapping("/number/{receiptNumber}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<FeeReceiptResponse> getReceiptByNumber(
            @PathVariable String receiptNumber,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_ADMIN"));

        if (isAdmin) {

            return ResponseEntity.ok(
                    feeReceiptService.getReceiptByNumber(
                            receiptNumber));
        }

        return ResponseEntity.ok(
                feeReceiptService.getReceiptByNumber(
                        receiptNumber,
                        authentication));
    }
}