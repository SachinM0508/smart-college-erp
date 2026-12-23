package com.college.erp.service;

import com.college.erp.dto.FeeReceiptResponse;
import com.college.erp.entity.FeeReceipt;
import com.college.erp.entity.Payment;
import com.college.erp.entity.PaymentStatus;
import com.college.erp.entity.Student;
import com.college.erp.repository.FeeReceiptRepository;
import com.college.erp.repository.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;

@Service
public class FeeReceiptService {

    private final FeeReceiptRepository feeReceiptRepository;
    private final PaymentRepository paymentRepository;
    private final StudentAccessService studentAccessService;

    public FeeReceiptService(
            FeeReceiptRepository feeReceiptRepository,
            PaymentRepository paymentRepository,
            StudentAccessService studentAccessService) {

        this.feeReceiptRepository = feeReceiptRepository;
        this.paymentRepository = paymentRepository;
        this.studentAccessService = studentAccessService;
    }

    // =========================================================
    // GENERATE RECEIPT
    // ADMIN ONLY
    // =========================================================

    public FeeReceiptResponse generateReceipt(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found"));

        // Only successful payments can have receipts
        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Receipt can only be generated for successful payments");
        }

        // Prevent duplicate receipt
        if (feeReceiptRepository.existsByPaymentId(paymentId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Receipt already exists for this payment");
        }

        // Generate receipt number
        String receiptNumber = generateReceiptNumber();

        // Create receipt
        FeeReceipt receipt = new FeeReceipt();

        receipt.setReceiptNumber(receiptNumber);
        receipt.setPayment(payment);
        receipt.setReceiptDate(LocalDateTime.now());
        receipt.setGenerated(true);

        FeeReceipt savedReceipt =
                feeReceiptRepository.save(receipt);

        return convertToResponse(savedReceipt);
    }

    // =========================================================
    // GET ALL RECEIPTS
    // ADMIN
    // =========================================================

    public List<FeeReceiptResponse> getAllReceipts() {

        return feeReceiptRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // =========================================================
    // GET RECEIPT BY ID
    // ADMIN
    // =========================================================

    public FeeReceiptResponse getReceiptById(Long id) {

        FeeReceipt receipt = feeReceiptRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Fee receipt not found"));

        return convertToResponse(receipt);
    }

    // =========================================================
    // GET RECEIPT BY ID
    // STUDENT
    // STUDENT CAN ONLY SEE OWN RECEIPT
    // =========================================================

    public FeeReceiptResponse getReceiptById(
            Long id,
            Authentication authentication) {

        FeeReceipt receipt = feeReceiptRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Fee receipt not found"));

        validateStudentOwnership(receipt, authentication);

        return convertToResponse(receipt);
    }

    // =========================================================
    // GET RECEIPT BY PAYMENT ID
    // ADMIN
    // =========================================================

    public FeeReceiptResponse getReceiptByPaymentId(
            Long paymentId) {

        FeeReceipt receipt =
                feeReceiptRepository.findByPaymentId(paymentId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Fee receipt not found for this payment"));

        return convertToResponse(receipt);
    }

    // =========================================================
    // GET RECEIPT BY PAYMENT ID
    // STUDENT
    // STUDENT CAN ONLY SEE OWN RECEIPT
    // =========================================================

    public FeeReceiptResponse getReceiptByPaymentId(
            Long paymentId,
            Authentication authentication) {

        FeeReceipt receipt =
                feeReceiptRepository.findByPaymentId(paymentId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Fee receipt not found for this payment"));

        validateStudentOwnership(receipt, authentication);

        return convertToResponse(receipt);
    }

    // =========================================================
    // GET RECEIPT BY RECEIPT NUMBER
    // ADMIN
    // =========================================================

    public FeeReceiptResponse getReceiptByNumber(
            String receiptNumber) {

        FeeReceipt receipt =
                feeReceiptRepository.findByReceiptNumber(receiptNumber)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Fee receipt not found"));

        return convertToResponse(receipt);
    }

    // =========================================================
    // GET RECEIPT BY RECEIPT NUMBER
    // STUDENT
    // STUDENT CAN ONLY SEE OWN RECEIPT
    // =========================================================

    public FeeReceiptResponse getReceiptByNumber(
            String receiptNumber,
            Authentication authentication) {

        FeeReceipt receipt =
                feeReceiptRepository.findByReceiptNumber(receiptNumber)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Fee receipt not found"));

        validateStudentOwnership(receipt, authentication);

        return convertToResponse(receipt);
    }

    // =========================================================
    // STUDENT OWNERSHIP VALIDATION
    // =========================================================

    private void validateStudentOwnership(
            FeeReceipt receipt,
            Authentication authentication) {

        Student loggedInStudent =
                studentAccessService.getStudentForAuthentication(
                        authentication);

        if (receipt.getPayment() == null
                || receipt.getPayment().getStudentFee() == null
                || receipt.getPayment().getStudentFee().getStudent() == null) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Receipt is not linked to a student");
        }

        Long receiptStudentId =
                receipt.getPayment()
                        .getStudentFee()
                        .getStudent()
                        .getId();

        if (!loggedInStudent.getId().equals(receiptStudentId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied");
        }
    }

    // =========================================================
    // GENERATE RECEIPT NUMBER
    // =========================================================

    private String generateReceiptNumber() {

        int year = Year.now().getValue();

        long nextNumber =
                feeReceiptRepository.count() + 1;

        return String.format(
                "FEE-%d-%06d",
                year,
                nextNumber);
    }

    // =========================================================
    // ENTITY → DTO
    // =========================================================

    private FeeReceiptResponse convertToResponse(
            FeeReceipt receipt) {

        FeeReceiptResponse response =
                new FeeReceiptResponse();

        response.setId(receipt.getId());
        response.setReceiptNumber(
                receipt.getReceiptNumber());
        response.setReceiptDate(
                receipt.getReceiptDate());
        response.setGenerated(
                receipt.getGenerated());

        Payment payment = receipt.getPayment();

        if (payment != null) {

            response.setPaymentId(
                    payment.getId());

            response.setAmount(
                    payment.getAmount());

            response.setPaymentMethod(
                    payment.getPaymentMethod());

            response.setPaymentStatus(
                    payment.getStatus());

            response.setTransactionId(
                    payment.getTransactionId());

            response.setPaymentDate(
                    payment.getPaymentDate());

            if (payment.getStudentFee() != null) {

                response.setStudentFeeId(
                        payment.getStudentFee().getId());

                if (payment.getStudentFee().getStudent() != null) {

                    response.setStudentId(
                            payment.getStudentFee()
                                    .getStudent()
                                    .getId());

                    response.setStudentName(
                            payment.getStudentFee()
                                    .getStudent()
                                    .getName());
                }
            }
        }

        return response;
    }
}
