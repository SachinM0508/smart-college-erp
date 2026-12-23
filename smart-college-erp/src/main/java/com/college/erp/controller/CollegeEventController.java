
package com.college.erp.controller;

import com.college.erp.dto.EventCreateRequest;
import com.college.erp.entity.Role;
import com.college.erp.dto.EventResponse;
import com.college.erp.entity.EventCategory;
import com.college.erp.entity.EventStatus;
import com.college.erp.exception.ResourceNotFoundException;
import com.college.erp.repository.UserRepository;
import com.college.erp.service.CollegeEventService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class CollegeEventController {

    private final CollegeEventService eventService;
    private final UserRepository userRepository;

    public CollegeEventController(
            CollegeEventService eventService,
            UserRepository userRepository) {

        this.eventService = eventService;
        this.userRepository = userRepository;
    }

    // Create a new event
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<EventResponse> createEvent(
            @Valid @RequestBody EventCreateRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        Long adminUserId = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Admin user not found"))
                .getId();

        EventResponse response =
                eventService.createEvent(request, adminUserId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // Get all events
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<EventResponse>> getAllEvents() {

        return ResponseEntity.ok(eventService.getAllEvents());
    }

    // Get event by ID
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<EventResponse> getEventById(
            @PathVariable Long id) {

        return ResponseEntity.ok(eventService.getEventById(id));
    }

    // Update event
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<EventResponse> updateEvent(
            @PathVariable Long id,
            @Valid @RequestBody EventCreateRequest request) {

        return ResponseEntity.ok(
                eventService.updateEvent(id, request));
    }

    // Publish event
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/publish")
    public ResponseEntity<EventResponse> publishEvent(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                eventService.publishEvent(id));
    }

    // Cancel event
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<EventResponse> cancelEvent(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                eventService.cancelEvent(id));
    }


    // Get published events visible to the logged-in student
    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/student/visible")
    public ResponseEntity<List<EventResponse>> getVisibleEventsForStudent(
            Authentication authentication) {

        String email = authentication.getName();

        Long studentUserId = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student user not found"))
                .getId();

        return ResponseEntity.ok(
                eventService.getVisibleEventsForStudent(studentUserId));
    }

    // Get events by status
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/status/{status}")
    public ResponseEntity<List<EventResponse>> getEventsByStatus(
            @PathVariable EventStatus status) {

        return ResponseEntity.ok(
                eventService.getEventsByStatus(status));
    }

    // Get events by category
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/category/{category}")
    public ResponseEntity<List<EventResponse>> getEventsByCategory(
            @PathVariable EventCategory category) {

        return ResponseEntity.ok(
                eventService.getEventsByCategory(category));
    }

    // Filter events by status and/or category
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/filter")
    public ResponseEntity<List<EventResponse>> getFilteredEvents(
            @RequestParam(required = false) EventStatus status,
            @RequestParam(required = false) EventCategory category) {

        if (status != null && category != null) {
            return ResponseEntity.ok(
                    eventService.getEventsByStatusAndCategory(
                            status, category));
        }

        if (status != null) {
            return ResponseEntity.ok(
                    eventService.getEventsByStatus(status));
        }

        if (category != null) {
            return ResponseEntity.ok(
                    eventService.getEventsByCategory(category));
        }

        return ResponseEntity.ok(eventService.getAllEvents());
    }
}
