package com.college.erp.controller;

import com.college.erp.dto.StudentMarkCreateRequest;
import com.college.erp.dto.StudentMarkResponse;
import com.college.erp.service.StudentMarkService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student-marks")
public class StudentMarkController {

    private final StudentMarkService studentMarkService;

    public StudentMarkController(
            StudentMarkService studentMarkService) {
        this.studentMarkService = studentMarkService;
    }

    @PostMapping
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'MARKS_ENTER')")
    public ResponseEntity<StudentMarkResponse> createMark(
            @RequestBody StudentMarkCreateRequest request) {

        return ResponseEntity.ok(
                studentMarkService.createMark(request)
        );
    }

    @GetMapping
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'MARKS_VIEW')")
    public ResponseEntity<List<StudentMarkResponse>> getAllMarks() {

        return ResponseEntity.ok(
                studentMarkService.getAllMarks()
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'MARKS_VIEW')")
    public ResponseEntity<StudentMarkResponse> getMarkById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                studentMarkService.getMarkById(id)
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'MARKS_ENTER')")
    public ResponseEntity<StudentMarkResponse> updateMark(
            @PathVariable Long id,
            @RequestBody StudentMarkCreateRequest request) {

        return ResponseEntity.ok(
                studentMarkService.updateMark(id, request)
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'MARKS_ENTER')")
    public ResponseEntity<Void> deleteMark(
            @PathVariable Long id) {

        studentMarkService.deleteMark(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'MARKS_VIEW')")
    public ResponseEntity<List<StudentMarkResponse>> getMarksByStudent(
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                studentMarkService.getMarksByStudent(studentId)
        );
    }

    @GetMapping("/subject/{subjectId}")
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'MARKS_VIEW')")
    public ResponseEntity<List<StudentMarkResponse>> getMarksBySubject(
            @PathVariable Long subjectId) {

        return ResponseEntity.ok(
                studentMarkService.getMarksBySubject(subjectId)
        );
    }

    @GetMapping("/exam/{examId}")
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'MARKS_VIEW')")
    public ResponseEntity<List<StudentMarkResponse>> getMarksByExam(
            @PathVariable Long examId) {

        return ResponseEntity.ok(
                studentMarkService.getMarksByExam(examId)
        );
    }

    @GetMapping("/student/{studentId}/exam/{examId}")
    @PreAuthorize("@permissionChecker.hasPermission(authentication, 'MARKS_VIEW')")
    public ResponseEntity<List<StudentMarkResponse>>
    getMarksByStudentAndExam(
            @PathVariable Long studentId,
            @PathVariable Long examId) {

        return ResponseEntity.ok(
                studentMarkService.getMarksByStudentAndExam(
                        studentId,
                        examId
                )
        );
    }
}