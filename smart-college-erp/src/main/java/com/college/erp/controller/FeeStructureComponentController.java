package com.college.erp.controller;

import com.college.erp.entity.FeeStructureComponent;
import com.college.erp.service.FeeStructureComponentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/fee-structure-components")
public class FeeStructureComponentController {

    private final FeeStructureComponentService service;

    public FeeStructureComponentController(
            FeeStructureComponentService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FeeStructureComponent> create(
            @RequestParam Long feeStructureId,
            @RequestParam Long feeComponentId,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) Boolean mandatory) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.create(
                        feeStructureId,
                        feeComponentId,
                        amount,
                        mandatory));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<FeeStructureComponent>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<FeeStructureComponent> getById(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping("/fee-structure/{feeStructureId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<FeeStructureComponent>> getByFeeStructure(
            @PathVariable Long feeStructureId) {

        return ResponseEntity.ok(
                service.getByFeeStructure(feeStructureId));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FeeStructureComponent> update(
            @PathVariable Long id,
            @RequestParam Long feeStructureId,
            @RequestParam Long feeComponentId,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) Boolean mandatory) {

        return ResponseEntity.ok(
                service.update(
                        id,
                        feeStructureId,
                        feeComponentId,
                        amount,
                        mandatory));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(
            @PathVariable Long id) {

        service.delete(id);

        return ResponseEntity.noContent().build();
    }
}