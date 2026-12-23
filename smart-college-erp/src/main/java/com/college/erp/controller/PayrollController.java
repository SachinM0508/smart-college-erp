package com.college.erp.controller;

import com.college.erp.dto.PayrollCreateRequest;
import com.college.erp.dto.PayrollResponse;
import com.college.erp.entity.PayrollType;
import com.college.erp.service.PayrollService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payroll")
public class PayrollController {

    private final PayrollService payrollService;

    public PayrollController(PayrollService payrollService) {
        this.payrollService = payrollService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PayrollResponse> createPayroll(
            @RequestBody PayrollCreateRequest request) {

        return ResponseEntity.ok(
                payrollService.createPayroll(request)
        );
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PayrollResponse>> getAllPayrolls() {

        return ResponseEntity.ok(
                payrollService.getAllPayrolls()
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PayrollResponse> getPayrollById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                payrollService.getPayrollById(id)
        );
    }

    @GetMapping("/person")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PayrollResponse>> getPayrollByPerson(
            @RequestParam PayrollType personType,
            @RequestParam Long personId) {

        return ResponseEntity.ok(
                payrollService.getPayrollByPerson(
                        personType,
                        personId
                )
        );
    }

    @GetMapping("/month")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PayrollResponse>> getPayrollByMonth(
            @RequestParam Integer month,
            @RequestParam Integer year) {

        return ResponseEntity.ok(
                payrollService.getPayrollByMonth(month, year)
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PayrollResponse> updatePayroll(
            @PathVariable Long id,
            @RequestBody PayrollCreateRequest request) {

        return ResponseEntity.ok(
                payrollService.updatePayroll(id, request)
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletePayroll(
            @PathVariable Long id) {

        payrollService.deletePayroll(id);

        return ResponseEntity.noContent().build();
    }
}