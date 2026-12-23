package com.college.erp.controller;

import com.college.erp.dto.SubjectRegistrationCreateRequest;
import com.college.erp.dto.SubjectRegistrationResponse;
import com.college.erp.service.SubjectRegistrationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subject-registrations")
public class SubjectRegistrationController {

    private final SubjectRegistrationService registrationService;

    public SubjectRegistrationController(
            SubjectRegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SubjectRegistrationResponse> createRegistration(
            @RequestBody SubjectRegistrationCreateRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(registrationService.createRegistration(request));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<SubjectRegistrationResponse>> getAllRegistrations() {

        return ResponseEntity.ok(
                registrationService.getAllRegistrations()
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<SubjectRegistrationResponse> getRegistrationById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                registrationService.getRegistrationById(id)
        );
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<SubjectRegistrationResponse>> getByStudent(
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                registrationService.getByStudent(studentId)
        );
    }

    @GetMapping("/subject/{subjectId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<SubjectRegistrationResponse>> getBySubject(
            @PathVariable Long subjectId) {

        return ResponseEntity.ok(
                registrationService.getBySubject(subjectId)
        );
    }

    @GetMapping("/group/{studentGroupId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<SubjectRegistrationResponse>> getByStudentGroup(
            @PathVariable Long studentGroupId) {

        return ResponseEntity.ok(
                registrationService.getByStudentGroup(studentGroupId)
        );
    }

    @GetMapping("/academic-year/{academicYearId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<SubjectRegistrationResponse>> getByAcademicYear(
            @PathVariable Long academicYearId) {

        return ResponseEntity.ok(
                registrationService.getByAcademicYear(academicYearId)
        );
    }

    @GetMapping("/student/{studentId}/academic-year/{academicYearId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<SubjectRegistrationResponse>>
    getByStudentAndAcademicYear(
            @PathVariable Long studentId,
            @PathVariable Long academicYearId) {

        return ResponseEntity.ok(
                registrationService.getByStudentAndAcademicYear(
                        studentId,
                        academicYearId
                )
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SubjectRegistrationResponse> updateRegistration(
            @PathVariable Long id,
            @RequestBody SubjectRegistrationCreateRequest request) {

        return ResponseEntity.ok(
                registrationService.updateRegistration(id, request)
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteRegistration(
            @PathVariable Long id) {

        registrationService.deleteRegistration(id);

        return ResponseEntity.noContent().build();
    }
}