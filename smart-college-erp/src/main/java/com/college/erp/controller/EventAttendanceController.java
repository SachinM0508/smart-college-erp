
package com.college.erp.controller;

import com.college.erp.dto.EventAttendanceRequest;
import com.college.erp.dto.EventAttendanceSummaryResponse;
import com.college.erp.dto.EventRegistrationResponse;
import com.college.erp.service.EventRegistrationService;
import com.college.erp.service.EventExcelExportService;

import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/events")
public class EventAttendanceController {

    private final EventRegistrationService registrationService;
    private final EventExcelExportService excelExportService;

    public EventAttendanceController(
            EventRegistrationService registrationService,
            EventExcelExportService excelExportService) {

        this.registrationService = registrationService;
        this.excelExportService = excelExportService;
    }

    // Get event attendance - ADMIN only
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{eventId}/attendance")
    public ResponseEntity<
            List<EventRegistrationResponse.RegistrationMemberResponse>>
    getEventAttendance(@PathVariable Long eventId) {

        return ResponseEntity.ok(
                registrationService.getEventAttendance(eventId)
        );
    }

    // Mark student attendance - ADMIN only
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{eventId}/attendance/{studentId}")
    public ResponseEntity<
            EventRegistrationResponse.RegistrationMemberResponse>
    markEventAttendance(
            @PathVariable Long eventId,
            @PathVariable Long studentId,
            @Valid @RequestBody EventAttendanceRequest request) {

        return ResponseEntity.ok(
                registrationService.markEventAttendance(
                        eventId,
                        studentId,
                        request
                )
        );
    }

    // Get event attendance summary - ADMIN only
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{eventId}/attendance/summary")
    public ResponseEntity<EventAttendanceSummaryResponse>
    getEventAttendanceSummary(@PathVariable Long eventId) {

        return ResponseEntity.ok(
                registrationService.getEventAttendanceSummary(eventId)
        );
    }

    // Get complete event participant report - ADMIN only
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{eventId}/participants/report")
    public ResponseEntity<Map<String, Object>> getEventParticipantReport(
            @PathVariable Long eventId) {

        return ResponseEntity.ok(
                registrationService.getEventParticipantReport(eventId)
        );
    }

    // Export event participant report to Excel - ADMIN only
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{eventId}/participants/export")
    public ResponseEntity<byte[]> exportParticipantReport(
            @PathVariable Long eventId) throws IOException {

        byte[] excelFile =
                excelExportService.exportParticipantReport(eventId);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=event_" + eventId + "_participants.xlsx"
                )
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                ))
                .body(excelFile);
    }

    // Export event attendance report to Excel - ADMIN only
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{eventId}/attendance/export")
    public ResponseEntity<byte[]> exportAttendanceReport(
            @PathVariable Long eventId) throws IOException {

        byte[] excelFile =
                excelExportService.exportAttendanceReport(eventId);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=event_" + eventId + "_attendance.xlsx"
                )
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                ))
                .body(excelFile);
    }
}
