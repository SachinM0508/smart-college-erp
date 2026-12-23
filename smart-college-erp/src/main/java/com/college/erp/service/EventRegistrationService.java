
package com.college.erp.service;

import com.college.erp.dto.EventRegistrationRequest;
import com.college.erp.dto.EventRegistrationResponse;
import com.college.erp.dto.EventAttendanceRequest;
import com.college.erp.dto.EventAttendanceSummaryResponse;

import com.college.erp.entity.*;
import com.college.erp.exception.ResourceNotFoundException;
import com.college.erp.exception.ValidationException;

import com.college.erp.repository.CollegeEventRepository;
import com.college.erp.repository.EventRegistrationMemberRepository;
import com.college.erp.repository.EventRegistrationRepository;
import com.college.erp.repository.StudentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class EventRegistrationService {

    private final CollegeEventRepository eventRepository;
    private final EventRegistrationRepository registrationRepository;
    private final EventRegistrationMemberRepository memberRepository;
    private final StudentRepository studentRepository;

    public EventRegistrationService(
            CollegeEventRepository eventRepository,
            EventRegistrationRepository registrationRepository,
            EventRegistrationMemberRepository memberRepository,
            StudentRepository studentRepository) {

        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.memberRepository = memberRepository;
        this.studentRepository = studentRepository;
    }

    // =========================================================
    // 1. REGISTER STUDENT FOR EVENT
    // =========================================================

    @Transactional
    public EventRegistrationResponse registerForEvent(
            Long eventId,
            Long userId,
            EventRegistrationRequest request) {

        // Find event
        CollegeEvent event = eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Event not found"));

        // Find logged-in student
        Student teamLeader = studentRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student profile not found"));

        // Validate event registration
        validateEventRegistration(event);

        // Validate selected students
        List<Long> studentIds = request.getStudentIds();

        if (studentIds == null || studentIds.isEmpty()) {
            throw new ValidationException(
                    "At least one student must be selected");
        }

        // Prevent duplicate student IDs in request
        Set<Long> uniqueStudentIds = new HashSet<>(studentIds);

        if (uniqueStudentIds.size() != studentIds.size()) {
            throw new ValidationException(
                    "Duplicate student IDs are not allowed");
        }

        // Authenticated student must be part of the registration
        if (!uniqueStudentIds.contains(teamLeader.getId())) {
            throw new ValidationException(
                    "You must include yourself in the registration");
        }

        // Determine registration type
        EventRegistrationType registrationType =
                studentIds.size() == 1
                        ? EventRegistrationType.INDIVIDUAL
                        : EventRegistrationType.TEAM;

        validateRegistrationType(event, registrationType);

        // Validate team configuration
        validateTeamSize(event, registrationType, studentIds.size());

        // Retrieve selected students
        List<Student> students =
                studentRepository.findAllById(studentIds);

        if (students.size() != studentIds.size()) {
            throw new ResourceNotFoundException(
                    "One or more selected students were not found");
        }

        // Validate eligibility of EVERY selected student
        for (Student student : students) {
            validateStudentVisibility(event, student);
        }

        Map<Long, Student> studentMap = students.stream()
                .collect(Collectors.toMap(
                        Student::getId,
                        Function.identity()
                ));

        // Validate team leader
        if (!studentMap.containsKey(teamLeader.getId())) {
            throw new ValidationException(
                    "Authenticated student must be the team leader");
        }

        // Prevent duplicate participation
        validateDuplicateParticipation(eventId, studentIds);

        // Validate event capacity
        validateEventCapacity(event, studentIds.size());

        // Create registration
        EventRegistration registration = new EventRegistration();

        registration.setEvent(event);
        registration.setRegistrationType(registrationType);
        registration.setTeamLeader(teamLeader);
        registration.setStatus(EventRegistrationStatus.REGISTERED);

        if (registrationType == EventRegistrationType.TEAM) {

            String teamName = request.getTeamName();

            if (teamName != null && teamName.trim().length() > 100) {
                throw new ValidationException(
                        "Team name cannot exceed 100 characters");
            }

            registration.setTeamName(
                    teamName == null || teamName.isBlank()
                            ? null
                            : teamName.trim()
            );
        }

        EventRegistration savedRegistration =
                registrationRepository.save(registration);

        // Save individual team members
        List<EventRegistrationMember> members = new ArrayList<>();

        for (Long studentId : studentIds) {

            EventRegistrationMember member =
                    new EventRegistrationMember();

            member.setRegistration(savedRegistration);
            member.setStudent(studentMap.get(studentId));
            member.setAttendanceStatus(
                    EventAttendanceStatus.NOT_MARKED);

            members.add(member);
        }

        memberRepository.saveAll(members);

        return convertToResponse(savedRegistration);
    }

    // =========================================================
    // 2. VALIDATE EVENT REGISTRATION
    // =========================================================

    private void validateEventRegistration(CollegeEvent event) {

        if (event.getStatus() != EventStatus.PUBLISHED) {
            throw new ValidationException(
                    "Registration is available only for published events");
        }

        LocalDateTime now = LocalDateTime.now();

        if (now.isBefore(event.getRegistrationStart())) {
            throw new ValidationException(
                    "Event registration has not started yet");
        }

        if (now.isAfter(event.getRegistrationEnd())) {
            throw new ValidationException(
                    "Event registration is closed");
        }

        if (!event.getEndDateTime().isAfter(now)) {
            throw new ValidationException(
                    "This event has already ended");
        }
    }

    // =========================================================
    // 3. VALIDATE STUDENT VISIBILITY
    // =========================================================

    private void validateStudentVisibility(
            CollegeEvent event,
            Student student) {

        // College-wide events are open to all students
        if (event.getVisibility() == EventVisibility.COLLEGE_WIDE) {
            return;
        }

        // Targeted events require valid academic assignments
        if (student.getStudentGroup() == null ||
                student.getStudentGroup().getCourse() == null ||
                student.getStudentGroup().getCourse().getDepartment() == null) {

            throw new ValidationException(
                    "Student group, course or department is not assigned");
        }

        Long departmentId = student.getStudentGroup()
                .getCourse()
                .getDepartment()
                .getId();

        Long studentGroupId = student.getStudentGroup().getId();

        boolean visible = eventRepository.findVisibleEventsForStudent(
                        EventStatus.PUBLISHED,
                        EventVisibility.COLLEGE_WIDE,
                        EventVisibility.TARGETED,
                        departmentId,
                        studentGroupId
                )
                .stream()
                .anyMatch(visibleEvent ->
                        visibleEvent.getId().equals(event.getId()));

        if (!visible) {
            throw new ValidationException(
                    "Student " + student.getStudentId() +
                            " is not eligible to register for this event");
        }
    }

    // =========================================================
    // 4. VALIDATE REGISTRATION TYPE
    // =========================================================

    private void validateRegistrationType(
            CollegeEvent event,
            EventRegistrationType requestedType) {

        EventRegistrationType allowedType =
                event.getRegistrationType();

        if (allowedType != EventRegistrationType.BOTH &&
                allowedType != requestedType) {

            throw new ValidationException(
                    "This event does not allow " +
                            requestedType.name().toLowerCase() +
                            " registration");
        }
    }

    // =========================================================
    // 5. VALIDATE TEAM SIZE
    // =========================================================

    private void validateTeamSize(
            CollegeEvent event,
            EventRegistrationType registrationType,
            int memberCount) {

        if (registrationType == EventRegistrationType.INDIVIDUAL) {

            if (memberCount != 1) {
                throw new ValidationException(
                        "Individual registration must contain exactly one student");
            }

            return;
        }

        if (event.getMinTeamSize() == null ||
                event.getMaxTeamSize() == null) {

            throw new ValidationException(
                    "Team size configuration is missing");
        }

        if (memberCount < event.getMinTeamSize()) {
            throw new ValidationException(
                    "Minimum team size is " +
                            event.getMinTeamSize());
        }

        if (memberCount > event.getMaxTeamSize()) {
            throw new ValidationException(
                    "Maximum team size is " +
                            event.getMaxTeamSize());
        }
    }

    // =========================================================
    // 6. PREVENT DUPLICATE PARTICIPATION
    // =========================================================

    private void validateDuplicateParticipation(
            Long eventId,
            List<Long> studentIds) {

        for (Long studentId : studentIds) {

            boolean alreadyRegistered =
                    memberRepository.existsActiveParticipation(
                            eventId,
                            studentId,
                            EventRegistrationStatus.REGISTERED
                    );

            if (alreadyRegistered) {
                throw new ValidationException(
                        "Student with ID " + studentId +
                                " is already registered for this event");
            }
        }
    }

    // =========================================================
    // 7. VALIDATE EVENT CAPACITY
    // =========================================================

    private void validateEventCapacity(
            CollegeEvent event,
            int requestedParticipants) {

        Integer maxParticipants = event.getMaxParticipants();

        // Null capacity means unlimited
        if (maxParticipants == null) {
            return;
        }

        long currentParticipants =
                memberRepository.countParticipantsByEvent(
                        event.getId(),
                        EventRegistrationStatus.REGISTERED
                );

        if (currentParticipants + requestedParticipants >
                maxParticipants) {

            throw new ValidationException(
                    "Not enough event capacity available. Remaining seats: " +
                            Math.max(0, maxParticipants - currentParticipants));
        }
    }

    // =========================================================
    // 8. CONVERT REGISTRATION TO RESPONSE DTO
    // =========================================================

    private EventRegistrationResponse convertToResponse(
            EventRegistration registration) {

        EventRegistrationResponse response =
                new EventRegistrationResponse();

        response.setRegistrationId(registration.getId());

        response.setEventId(
                registration.getEvent().getId());

        response.setEventName(
                registration.getEvent().getEventName());

        response.setRegistrationType(
                registration.getRegistrationType());

        response.setTeamName(
                registration.getTeamName());

        response.setTeamLeaderId(
                registration.getTeamLeader().getId());

        response.setTeamLeaderName(
                registration.getTeamLeader().getName());

        response.setStatus(
                registration.getStatus());

        response.setRegisteredAt(
                registration.getRegisteredAt());

        List<EventRegistrationResponse.RegistrationMemberResponse>
                memberResponses = new ArrayList<>();

        for (EventRegistrationMember member :
                memberRepository.findByRegistrationId(
                        registration.getId())) {

            EventRegistrationResponse.RegistrationMemberResponse
                    memberResponse =
                    new EventRegistrationResponse.RegistrationMemberResponse();

            memberResponse.setStudentId(
                    member.getStudent().getId());

            memberResponse.setStudentCode(
                    member.getStudent().getStudentId());

            memberResponse.setStudentName(
                    member.getStudent().getName());

            memberResponse.setAttendanceStatus(
                    member.getAttendanceStatus());

            memberResponses.add(memberResponse);
        }

        response.setMembers(memberResponses);

        return response;
    }

    // =========================================================
    // 9. GET EVENT ATTENDANCE
    // =========================================================

    @Transactional(readOnly = true)
    public List<EventRegistrationResponse.RegistrationMemberResponse>
    getEventAttendance(Long eventId) {

        // Verify event exists
        eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Event not found"));

        // Retrieve all registered participants
        List<EventRegistrationMember> members =
                memberRepository.findByRegistrationEventIdAndRegistrationStatus(
                        eventId,
                        EventRegistrationStatus.REGISTERED
                );

        List<EventRegistrationResponse.RegistrationMemberResponse>
                responses = new ArrayList<>();

        for (EventRegistrationMember member : members) {

            EventRegistrationResponse.RegistrationMemberResponse response =
                    new EventRegistrationResponse.RegistrationMemberResponse();

            response.setStudentId(member.getStudent().getId());
            response.setStudentCode(member.getStudent().getStudentId());
            response.setStudentName(member.getStudent().getName());
            response.setAttendanceStatus(member.getAttendanceStatus());

            responses.add(response);
        }

        return responses;
    }

    // =========================================================
    // 10. MARK EVENT ATTENDANCE
    // =========================================================

    @Transactional
    public EventRegistrationResponse.RegistrationMemberResponse
    markEventAttendance(
            Long eventId,
            Long studentId,
            EventAttendanceRequest request) {

        // Verify event exists
        eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Event not found"));

        // Find registered participant
        EventRegistrationMember member =
                memberRepository.findByStudentId(studentId)
                        .stream()
                        .filter(m ->
                                m.getRegistration().getEvent().getId()
                                        .equals(eventId)
                                        && m.getRegistration().getStatus()
                                        == EventRegistrationStatus.REGISTERED
                        )
                        .findFirst()
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Registered student not found for this event"
                                ));

        // Validate attendance status
        if (request.getAttendanceStatus() ==
                EventAttendanceStatus.NOT_MARKED) {

            throw new ValidationException(
                    "Attendance must be PRESENT or ABSENT"
            );
        }

        // Update attendance
        member.setAttendanceStatus(request.getAttendanceStatus());
        member.setAttendanceMarkedAt(LocalDateTime.now());

        EventRegistrationMember savedMember =
                memberRepository.save(member);

        // Prepare response
        EventRegistrationResponse.RegistrationMemberResponse response =
                new EventRegistrationResponse.RegistrationMemberResponse();

        response.setStudentId(savedMember.getStudent().getId());
        response.setStudentCode(savedMember.getStudent().getStudentId());
        response.setStudentName(savedMember.getStudent().getName());
        response.setAttendanceStatus(savedMember.getAttendanceStatus());

        return response;
    }

    // =========================================================
    // 11. CANCEL REGISTRATION
    // =========================================================

    @Transactional
    public EventRegistrationResponse cancelRegistration(
            Long eventId,
            Long registrationId,
            Long userId) {

        // Find the event
        CollegeEvent event = eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Event not found"));

        // Find the registration
        EventRegistration registration =
                registrationRepository.findById(registrationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Registration not found"));

        // Verify that this registration belongs to the requested event
        if (!registration.getEvent().getId().equals(eventId)) {
            throw new ValidationException(
                    "Registration does not belong to this event");
        }

        // Allow cancellation only before the event starts
        if (!event.getStartDateTime().isAfter(LocalDateTime.now())) {
            throw new ValidationException(
                    "Registration cannot be cancelled after the event has started");
        }

        // Find the authenticated student's profile
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student profile not found"));

        // Only the team leader (or individual registrant) can cancel
        if (!registration.getTeamLeader().getId().equals(student.getId())) {
            throw new ValidationException(
                    "Only the registration owner or team leader can cancel this registration");
        }

        // Prevent cancelling an already cancelled registration
        if (registration.getStatus() == EventRegistrationStatus.CANCELLED) {
            throw new ValidationException(
                    "This registration has already been cancelled");
        }

        // Soft cancellation: preserve registration and member records
        registration.setStatus(EventRegistrationStatus.CANCELLED);

        EventRegistration cancelledRegistration =
                registrationRepository.save(registration);

        return convertToResponse(cancelledRegistration);
    }

    // =========================================================
    // 12. GET EVENT ATTENDANCE SUMMARY
    // =========================================================

    @Transactional(readOnly = true)
    public EventAttendanceSummaryResponse getEventAttendanceSummary(Long eventId) {

        // Verify event exists
        CollegeEvent event = eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Event not found"));

        // Get members from active registrations only
        List<EventRegistrationMember> members =
                memberRepository.findByRegistrationEventIdAndRegistrationStatus(
                        eventId,
                        EventRegistrationStatus.REGISTERED
                );

        // Calculate attendance counts
        long totalRegistered = members.size();

        long present = members.stream()
                .filter(member ->
                        member.getAttendanceStatus() == EventAttendanceStatus.PRESENT)
                .count();

        long absent = members.stream()
                .filter(member ->
                        member.getAttendanceStatus() == EventAttendanceStatus.ABSENT)
                .count();

        long notMarked = members.stream()
                .filter(member ->
                        member.getAttendanceStatus() == EventAttendanceStatus.NOT_MARKED)
                .count();

        // Calculate attendance percentage
        long markedCount = present + absent;

        double attendancePercentage = markedCount == 0
                ? 0.0
                : Math.round((present * 100.0 / markedCount) * 100.0) / 100.0;

        // Prepare response
        EventAttendanceSummaryResponse response =
                new EventAttendanceSummaryResponse();

        response.setEventId(event.getId());
        response.setEventName(event.getEventName());
        response.setTotalRegistered(totalRegistered);
        response.setPresent(present);
        response.setAbsent(absent);
        response.setNotMarked(notMarked);
        response.setAttendancePercentage(attendancePercentage);

        return response;
    }

    // =========================================================
    // 13. GET EVENT PARTICIPANT REPORT
    // =========================================================

    @Transactional(readOnly = true)
    public Map<String, Object> getEventParticipantReport(Long eventId) {

        CollegeEvent event = eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Event not found"));

        List<EventRegistrationResponse> activeRegistrations =
                registrationRepository.findByEventIdAndStatus(
                                eventId,
                                EventRegistrationStatus.REGISTERED
                        )
                        .stream()
                        .map(this::convertToResponse)
                        .toList();

        List<EventRegistrationResponse> cancelledRegistrations =
                registrationRepository.findByEventIdAndStatus(
                                eventId,
                                EventRegistrationStatus.CANCELLED
                        )
                        .stream()
                        .map(this::convertToResponse)
                        .toList();

        Map<String, Object> report = new java.util.LinkedHashMap<>();

        report.put("eventId", event.getId());
        report.put("eventName", event.getEventName());
        report.put("activeRegistrations", activeRegistrations);
        report.put("cancelledRegistrations", cancelledRegistrations);

        return report;
    }
}
