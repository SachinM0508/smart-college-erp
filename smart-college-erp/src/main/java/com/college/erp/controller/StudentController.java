package com.college.erp.controller;

import com.college.erp.dto.StudentCreateRequest;
import com.college.erp.dto.StudentResponse;
import com.college.erp.entity.Student;
import com.college.erp.service.StudentAccessService;
import com.college.erp.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;
    private final StudentAccessService studentAccessService;

    public StudentController(
            StudentService studentService,
            StudentAccessService studentAccessService) {

        this.studentService = studentService;
        this.studentAccessService = studentAccessService;
    }

    // Create student - ADMIN only
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<StudentResponse> createStudent(
            @RequestBody StudentCreateRequest request) {

        StudentResponse savedStudent =
                studentService.createStudent(request);

        return ResponseEntity.ok(savedStudent);
    }

    // Get all students - ADMIN only
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<StudentResponse>> getAllStudents() {

        List<StudentResponse> students =
                studentService.getAllStudents()
                        .stream()
                        .map(studentService::convertToResponse)
                        .toList();

        return ResponseEntity.ok(students);
    }

    // Get logged-in student's own profile
    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/me")
    public ResponseEntity<StudentResponse> getMyProfile(
            org.springframework.security.core.Authentication authentication) {

        Student student =
                studentAccessService.getStudentForAuthentication(
                        authentication);

        return ResponseEntity.ok(
                studentService.convertToResponse(student));
    }

    // Get student by ID - ADMIN only
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<StudentResponse> getStudentById(
            @PathVariable Long id) {

        return studentService.getStudentById(id)
                .map(studentService::convertToResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Update student - ADMIN only
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<StudentResponse> updateStudent(
            @PathVariable Long id,
            @RequestBody StudentCreateRequest request) {

        StudentResponse updatedStudent =
                studentService.updateStudent(id, request);

        return ResponseEntity.ok(updatedStudent);
    }

    // Delete student - ADMIN only
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(
            @PathVariable Long id) {

        studentService.deleteStudent(id);

        return ResponseEntity.noContent().build();
    }
}