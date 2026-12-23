package com.college.erp.controller;

import com.college.erp.dto.StudentFeeResponse;
import com.college.erp.service.StudentFeeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/student-fees")
public class StudentFeeController {

    private final StudentFeeService studentFeeService;

    public StudentFeeController(
            StudentFeeService studentFeeService) {

        this.studentFeeService = studentFeeService;
    }

    // =========================================================
    // CREATE STUDENT FEE
    // ADMIN ONLY
    // =========================================================

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StudentFeeResponse> createStudentFee(
            @RequestParam Long studentId,
            @RequestParam Long feeStructureId,
            @RequestParam Long academicYearId,
            @RequestParam(required = false) LocalDate dueDate) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(studentFeeService.createStudentFee(
                        studentId,
                        feeStructureId,
                        academicYearId,
                        dueDate));
    }

    // =========================================================
    // GET STUDENT FEES
    //
    // ADMIN  → ALL STUDENT FEES
    // STUDENT → OWN FEES ONLY
    // =========================================================

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<List<StudentFeeResponse>> getAllStudentFees(
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_ADMIN"));

        if (isAdmin) {

            return ResponseEntity.ok(
                    studentFeeService.getAllStudentFees());
        }

        return ResponseEntity.ok(
                studentFeeService.getByLoggedInStudent(
                        authentication));
    }

    // =========================================================
    // GET STUDENT FEE BY ID
    //
    // ADMIN  → ANY FEE
    // STUDENT → OWN FEE ONLY
    // =========================================================

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<StudentFeeResponse> getStudentFeeById(
            @PathVariable Long id,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_ADMIN"));

        if (isAdmin) {

            return ResponseEntity.ok(
                    studentFeeService.getStudentFeeById(id));
        }

        return ResponseEntity.ok(
                studentFeeService.getStudentFeeById(
                        id,
                        authentication));
    }

    // =========================================================
    // GET FEES BY STUDENT ID
    //
    // ADMIN  → ANY STUDENT
    // STUDENT → OWN STUDENT ID ONLY
    // =========================================================

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<List<StudentFeeResponse>> getByStudent(
            @PathVariable Long studentId,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_ADMIN"));

        if (isAdmin) {

            return ResponseEntity.ok(
                    studentFeeService.getByStudent(
                            studentId));
        }

        return ResponseEntity.ok(
                studentFeeService.getByStudent(
                        studentId,
                        authentication));
    }

    // =========================================================
    // GET FEES BY ACADEMIC YEAR
    //
    // ADMIN  → ALL STUDENTS IN THAT YEAR
    // STUDENT → OWN FEES IN THAT YEAR
    // =========================================================

    @GetMapping("/academic-year/{academicYearId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<List<StudentFeeResponse>> getByAcademicYear(
            @PathVariable Long academicYearId,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_ADMIN"));

        if (isAdmin) {

            return ResponseEntity.ok(
                    studentFeeService.getByAcademicYear(
                            academicYearId));
        }

        return ResponseEntity.ok(
                studentFeeService.getByAcademicYear(
                        academicYearId,
                        authentication));
    }

    // =========================================================
    // DELETE STUDENT FEE
    // ADMIN ONLY
    // =========================================================

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteStudentFee(
            @PathVariable Long id) {

        studentFeeService.deleteStudentFee(id);

        return ResponseEntity.noContent().build();
    }
}
