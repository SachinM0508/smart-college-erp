package com.college.erp.service;

import com.college.erp.dto.PaymentResponse;
import com.college.erp.entity.*;
import com.college.erp.repository.PaymentRepository;
import com.college.erp.repository.StudentFeeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;



@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final StudentFeeRepository studentFeeRepository;
    private final StudentAccessService studentAccessService;
    private final NotificationService notificationService;

    public PaymentService(
            PaymentRepository paymentRepository,
            StudentFeeRepository studentFeeRepository,
            StudentAccessService studentAccessService,
            NotificationService notificationService) {

        this.paymentRepository = paymentRepository;
        this.studentFeeRepository = studentFeeRepository;
        this.studentAccessService = studentAccessService;
        this.notificationService = notificationService;
    }

    // =========================================================
    // CREATE PAYMENT - ADMIN
    // =========================================================
    @Transactional
    public PaymentResponse createPayment(
            Long studentFeeId,
            BigDecimal amount,
            PaymentMethod paymentMethod,
            String transactionId,
            String remarks) {

        StudentFee studentFee = studentFeeRepository.findById(studentFeeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student fee not found"));

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment amount must be greater than zero");
        }

        if (paymentMethod == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment method is required");
        }

        if (transactionId != null
                && !transactionId.isBlank()
                && paymentRepository.existsByTransactionId(transactionId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Transaction ID already exists");
        }

        BigDecimal pendingAmount = studentFee.getPendingAmount();

        if (amount.compareTo(pendingAmount) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment amount cannot be greater than pending amount");
        }

        Payment payment = new Payment();

        payment.setStudentFee(studentFee);
        payment.setAmount(amount);
        payment.setPaymentMethod(paymentMethod);
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setTransactionId(transactionId);
        payment.setRemarks(remarks);
        payment.setPaymentDate(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);

        BigDecimal newPaidAmount =
                studentFee.getPaidAmount().add(amount);

        BigDecimal newPendingAmount =
                studentFee.getTotalAmount().subtract(newPaidAmount);

        studentFee.setPaidAmount(newPaidAmount);
        studentFee.setPendingAmount(newPendingAmount);

        if (newPendingAmount.compareTo(BigDecimal.ZERO) == 0) {
            studentFee.setStatus(FeeStatus.PAID);
        } else {
            studentFee.setStatus(FeeStatus.PARTIALLY_PAID);
        }

        studentFeeRepository.save(studentFee);

// Notify the student
        Student student = studentFee.getStudent();

        String paymentAmount = amount.toPlainString();

        if (student != null && student.getUser() != null) {

            notificationService.createNotification(
                    student.getUser().getId(),
                    "Fee Payment Successful",
                    "Your fee payment of Rs. " + paymentAmount
                            + " has been recorded successfully.",
                    NotificationType.FEE,
                    savedPayment.getId()
            );
        }

// Notify administrators
        notificationService.notifyRole(
                Role.ADMIN,
                "Fee Payment Received",
                "A fee payment of Rs. " + paymentAmount
                        + " has been recorded successfully.",
                NotificationType.FEE,
                savedPayment.getId()
        );

        return convertToResponse(savedPayment);
    }

    // =========================================================
    // GET ALL PAYMENTS - ADMIN
    // =========================================================

    public List<PaymentResponse> getAllPayments() {

        return paymentRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // =========================================================
    // GET LOGGED-IN STUDENT PAYMENTS
    // =========================================================

    public List<PaymentResponse> getPaymentsByLoggedInStudent(
            Authentication authentication) {

        Student loggedInStudent =
                studentAccessService.getStudentForAuthentication(authentication);

        return paymentRepository.findAll()
                .stream()
                .filter(payment ->
                        payment.getStudentFee() != null
                                && payment.getStudentFee().getStudent() != null
                                && payment.getStudentFee().getStudent().getId()
                                .equals(loggedInStudent.getId()))
                .map(this::convertToResponse)
                .toList();
    }

    // =========================================================
    // GET PAYMENT BY ID - ADMIN
    // =========================================================

    public PaymentResponse getPaymentById(Long id) {

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found"));

        return convertToResponse(payment);
    }

    // =========================================================
    // GET PAYMENT BY ID - STUDENT
    // STUDENT CAN ONLY SEE THEIR OWN PAYMENT
    // =========================================================

    public PaymentResponse getPaymentById(
            Long id,
            Authentication authentication) {

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found"));

        Student loggedInStudent =
                studentAccessService.getStudentForAuthentication(authentication);

        if (payment.getStudentFee() == null
                || payment.getStudentFee().getStudent() == null) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Payment is not linked to a student");
        }

        Long paymentStudentId =
                payment.getStudentFee()
                        .getStudent()
                        .getId();

        if (!loggedInStudent.getId().equals(paymentStudentId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied");
        }

        return convertToResponse(payment);
    }

    // =========================================================
    // GET PAYMENTS BY STUDENT FEE - ADMIN
    // =========================================================

    public List<PaymentResponse> getPaymentsByStudentFee(
            Long studentFeeId) {

        if (!studentFeeRepository.existsById(studentFeeId)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Student fee not found");
        }

        return paymentRepository.findByStudentFeeId(studentFeeId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // =========================================================
    // GET PAYMENTS BY STUDENT FEE - STUDENT
    // STUDENT CAN ONLY SEE THEIR OWN FEE PAYMENTS
    // =========================================================

    public List<PaymentResponse> getPaymentsByStudentFee(
            Long studentFeeId,
            Authentication authentication) {

        Student loggedInStudent =
                studentAccessService.getStudentForAuthentication(authentication);

        StudentFee studentFee =
                studentFeeRepository.findById(studentFeeId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Student fee not found"));

        if (studentFee.getStudent() == null
                || !loggedInStudent.getId()
                .equals(studentFee.getStudent().getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied");
        }

        return paymentRepository.findByStudentFeeId(studentFeeId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // =========================================================
    // CONVERT ENTITY → DTO
    // =========================================================

    private PaymentResponse convertToResponse(Payment payment) {

        PaymentResponse response = new PaymentResponse();

        response.setId(payment.getId());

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

        response.setAmount(payment.getAmount());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setStatus(payment.getStatus());
        response.setTransactionId(payment.getTransactionId());
        response.setGatewayOrderId(payment.getGatewayOrderId());
        response.setGatewayPaymentId(payment.getGatewayPaymentId());
        response.setPaymentDate(payment.getPaymentDate());
        response.setRemarks(payment.getRemarks());

        return response;
    }
}