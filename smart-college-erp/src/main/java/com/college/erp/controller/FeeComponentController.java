package com.college.erp.controller;

import com.college.erp.entity.FeeComponent;
import com.college.erp.service.FeeComponentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fee-components")
public class FeeComponentController {

    private final FeeComponentService feeComponentService;

    public FeeComponentController(
            FeeComponentService feeComponentService) {
        this.feeComponentService = feeComponentService;
    }

    // =========================================================
    // CREATE
    // =========================================================
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FeeComponent> createFeeComponent(
            @RequestBody FeeComponent feeComponent) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(feeComponentService.createFeeComponent(feeComponent));
    }

    // =========================================================
    // GET ALL
    // =========================================================
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<FeeComponent>> getAllFeeComponents() {

        return ResponseEntity.ok(
                feeComponentService.getAllFeeComponents()
        );
    }

    // =========================================================
    // GET BY ID
    // =========================================================
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<FeeComponent> getFeeComponentById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                feeComponentService.getFeeComponentById(id)
        );
    }

    // =========================================================
    // UPDATE
    // =========================================================
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FeeComponent> updateFeeComponent(
            @PathVariable Long id,
            @RequestBody FeeComponent feeComponent) {

        return ResponseEntity.ok(
                feeComponentService.updateFeeComponent(
                        id,
                        feeComponent
                )
        );
    }

    // =========================================================
    // DELETE
    // =========================================================
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteFeeComponent(
            @PathVariable Long id) {

        feeComponentService.deleteFeeComponent(id);

        return ResponseEntity.noContent().build();
    }
}