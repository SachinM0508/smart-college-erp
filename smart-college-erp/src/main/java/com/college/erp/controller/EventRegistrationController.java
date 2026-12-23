
package com.college.erp.controller;

import com.college.erp.dto.EventRegistrationRequest;
import com.college.erp.dto.EventRegistrationResponse;
import com.college.erp.exception.ResourceNotFoundException;
import com.college.erp.repository.UserRepository;
import com.college.erp.service.EventRegistrationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events")
public class EventRegistrationController {

    private final EventRegistrationService registrationService;
    private final UserRepository userRepository;

    public EventRegistrationController(
            EventRegistrationService registrationService,
            UserRepository userRepository) {

        this.registrationService = registrationService;
        this.userRepository = userRepository;
    }

    // Register an individual student or a team
    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping("/{eventId}/register")
    public ResponseEntity<EventRegistrationResponse> registerForEvent(
            @PathVariable Long eventId,
            @Valid @RequestBody EventRegistrationRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        Long studentUserId = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Student user not found"))
                .getId();

        EventRegistrationResponse response =
                registrationService.registerForEvent(
                        eventId,
                        studentUserId,
                        request
                );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // Cancel an individual or team registration
    @PreAuthorize("hasRole('STUDENT')")
    @PatchMapping("/{eventId}/registrations/{registrationId}/cancel")
    public ResponseEntity<EventRegistrationResponse> cancelRegistration(
            @PathVariable Long eventId,
            @PathVariable Long registrationId,
            Authentication authentication) {

        String email = authentication.getName();

        Long studentUserId = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Student user not found"))
                .getId();

        EventRegistrationResponse response =
                registrationService.cancelRegistration(
                        eventId,
                        registrationId,
                        studentUserId
                );

        return ResponseEntity.ok(response);
    }
}
