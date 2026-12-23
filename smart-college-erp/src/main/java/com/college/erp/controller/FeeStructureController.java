package com.college.erp.controller;

import com.college.erp.entity.AdmissionType;
import com.college.erp.entity.FeeStructure;
import com.college.erp.entity.FundingCategory;
import com.college.erp.entity.SeatType;
import com.college.erp.service.FeeStructureService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fee-structures")
public class FeeStructureController {

    private final FeeStructureService feeStructureService;

    public FeeStructureController(
            FeeStructureService feeStructureService) {
        this.feeStructureService = feeStructureService;
    }

    // =========================================================
    // CREATE
    // =========================================================
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FeeStructure> createFeeStructure(
            @RequestBody FeeStructure feeStructure) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(feeStructureService.createFeeStructure(feeStructure));
    }

    // =========================================================
    // GET ALL
    // =========================================================
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<FeeStructure>> getAllFeeStructures() {

        return ResponseEntity.ok(
                feeStructureService.getAllFeeStructures()
        );
    }

    // =========================================================
    // GET BY ID
    // =========================================================
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<FeeStructure> getFeeStructureById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                feeStructureService.getFeeStructureById(id)
        );
    }

    // =========================================================
    // GET BY COURSE
    // =========================================================
    @GetMapping("/course/{courseId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<FeeStructure>> getByCourse(
            @PathVariable Long courseId) {

        return ResponseEntity.ok(
                feeStructureService.getByCourse(courseId)
        );
    }

    // =========================================================
    // GET BY ACADEMIC YEAR
    // =========================================================
    @GetMapping("/academic-year/{academicYearId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<FeeStructure>> getByAcademicYear(
            @PathVariable Long academicYearId) {

        return ResponseEntity.ok(
                feeStructureService.getByAcademicYear(academicYearId)
        );
    }

    // =========================================================
    // GET BY ADMISSION TYPE
    // =========================================================
    @GetMapping("/admission-type/{admissionType}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<FeeStructure>> getByAdmissionType(
            @PathVariable AdmissionType admissionType) {

        return ResponseEntity.ok(
                feeStructureService.getByAdmissionType(admissionType)
        );
    }

    // =========================================================
    // GET BY SEAT TYPE
    // =========================================================
    @GetMapping("/seat-type/{seatType}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<FeeStructure>> getBySeatType(
            @PathVariable SeatType seatType) {

        return ResponseEntity.ok(
                feeStructureService.getBySeatType(seatType)
        );
    }

    // =========================================================
    // GET BY FUNDING CATEGORY
    // =========================================================
    @GetMapping("/funding-category/{fundingCategory}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<FeeStructure>> getByFundingCategory(
            @PathVariable FundingCategory fundingCategory) {

        return ResponseEntity.ok(
                feeStructureService.getByFundingCategory(fundingCategory)
        );
    }

    // =========================================================
    // UPDATE
    // =========================================================
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FeeStructure> updateFeeStructure(
            @PathVariable Long id,
            @RequestBody FeeStructure feeStructure) {

        return ResponseEntity.ok(
                feeStructureService.updateFeeStructure(
                        id,
                        feeStructure
                )
        );
    }

    // =========================================================
    // DELETE
    // =========================================================
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteFeeStructure(
            @PathVariable Long id) {

        feeStructureService.deleteFeeStructure(id);

        return ResponseEntity.noContent().build();
    }
}