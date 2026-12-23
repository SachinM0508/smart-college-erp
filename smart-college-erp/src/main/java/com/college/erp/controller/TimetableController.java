package com.college.erp.controller;

import com.college.erp.dto.TimetableCreateRequest;
import com.college.erp.dto.TimetableResponse;
import com.college.erp.service.TimetableService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/timetables")
public class TimetableController {

    private final TimetableService timetableService;

    public TimetableController(TimetableService timetableService) {
        this.timetableService = timetableService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TimetableResponse> createTimetable(
            @RequestBody TimetableCreateRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(timetableService.createTimetable(request));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<TimetableResponse>> getAllTimetables() {

        return ResponseEntity.ok(
                timetableService.getAllTimetables()
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<TimetableResponse> getTimetableById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                timetableService.getTimetableById(id)
        );
    }

    @GetMapping("/group/{studentGroupId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<TimetableResponse>> getByStudentGroup(
            @PathVariable Long studentGroupId) {

        return ResponseEntity.ok(
                timetableService.getByStudentGroup(studentGroupId)
        );
    }

    @GetMapping("/faculty/{facultyId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<TimetableResponse>> getByFaculty(
            @PathVariable Long facultyId) {

        return ResponseEntity.ok(
                timetableService.getByFaculty(facultyId)
        );
    }

    @GetMapping("/subject/{subjectId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<TimetableResponse>> getBySubject(
            @PathVariable Long subjectId) {

        return ResponseEntity.ok(
                timetableService.getBySubject(subjectId)
        );
    }

    @GetMapping("/academic-year/{academicYearId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<TimetableResponse>> getByAcademicYear(
            @PathVariable Long academicYearId) {

        return ResponseEntity.ok(
                timetableService.getByAcademicYear(academicYearId)
        );
    }

    @GetMapping("/day/{dayOfWeek}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<TimetableResponse>> getByDay(
            @PathVariable String dayOfWeek) {

        return ResponseEntity.ok(
                timetableService.getByDay(dayOfWeek)
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TimetableResponse> updateTimetable(
            @PathVariable Long id,
            @RequestBody TimetableCreateRequest request) {

        return ResponseEntity.ok(
                timetableService.updateTimetable(id, request)
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteTimetable(
            @PathVariable Long id) {

        timetableService.deleteTimetable(id);

        return ResponseEntity.noContent().build();
    }
}