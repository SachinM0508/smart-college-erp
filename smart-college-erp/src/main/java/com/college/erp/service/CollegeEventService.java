
package com.college.erp.service;

import com.college.erp.dto.EventCreateRequest;
import com.college.erp.dto.EventResponse;
import com.college.erp.entity.*;
import com.college.erp.exception.ResourceNotFoundException;
import com.college.erp.exception.ValidationException;
import com.college.erp.repository.*;
import com.college.erp.dto.EventResponse;
import com.college.erp.entity.Student;
import com.college.erp.repository.StudentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class CollegeEventService {
    private final NotificationService notificationService;
    private final CollegeEventRepository eventRepository;
    private final EventDepartmentRepository eventDepartmentRepository;
    private final EventStudentGroupRepository eventStudentGroupRepository;
    private final DepartmentRepository departmentRepository;
    private final StudentGroupRepository studentGroupRepository;
    private final UserRepository userRepository;
    private final FacultyRepository facultyRepository;
    private final EmployeeRepository employeeRepository;
    private final StudentRepository studentRepository;


    public CollegeEventService(
            CollegeEventRepository eventRepository,
            EventDepartmentRepository eventDepartmentRepository,
            EventStudentGroupRepository eventStudentGroupRepository,
            DepartmentRepository departmentRepository,
            StudentGroupRepository studentGroupRepository,
            UserRepository userRepository,
            FacultyRepository facultyRepository,
            StudentRepository studentRepository,
            EmployeeRepository employeeRepository,
            NotificationService notificationService) {

        this.eventRepository = eventRepository;
        this.eventDepartmentRepository = eventDepartmentRepository;
        this.eventStudentGroupRepository = eventStudentGroupRepository;
        this.departmentRepository = departmentRepository;
        this.studentGroupRepository = studentGroupRepository;
        this.userRepository = userRepository;
        this.facultyRepository = facultyRepository;
        this.employeeRepository = employeeRepository;
        this.studentRepository = studentRepository;
        this.notificationService = notificationService;
    }

    // =========================================================
    // 1. CREATE EVENT
    // =========================================================

    @Transactional
    public EventResponse createEvent(
            EventCreateRequest request,
            Long adminUserId) {

        validateEventDates(request);
        validateEventConfiguration(request);

        User admin = userRepository.findById(adminUserId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Admin user not found"));

        if (admin.getRole() != Role.ADMIN) {
            throw new ValidationException(
                    "Only administrators can create events");
        }

        User coordinator = validateCoordinator(
                request.getCoordinatorUserId());

        CollegeEvent event = new CollegeEvent();

        event.setEventName(request.getEventName().trim());
        event.setDescription(request.getDescription());
        event.setCategory(request.getCategory());
        event.setVenue(request.getVenue());

        event.setStartDateTime(request.getStartDateTime());
        event.setEndDateTime(request.getEndDateTime());

        event.setRegistrationStart(request.getRegistrationStart());
        event.setRegistrationEnd(request.getRegistrationEnd());

        event.setVisibility(request.getVisibility());
        event.setRegistrationType(request.getRegistrationType());

        event.setMaxParticipants(request.getMaxParticipants());
        event.setMinTeamSize(request.getMinTeamSize());
        event.setMaxTeamSize(request.getMaxTeamSize());

        event.setCoordinator(coordinator);
        event.setCreatedBy(admin);
        event.setStatus(EventStatus.DRAFT);

        CollegeEvent savedEvent = eventRepository.save(event);

        saveEventTargeting(savedEvent, request);

        return convertToResponse(savedEvent);
    }

    // =========================================================
    // 2. UPDATE EVENT
    // =========================================================

    @Transactional
    public EventResponse updateEvent(
            Long eventId,
            EventCreateRequest request) {

        CollegeEvent event = eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Event not found"));

        if (event.getStatus() == EventStatus.CANCELLED ||
                event.getStatus() == EventStatus.COMPLETED) {

            throw new ValidationException(
                    "Cancelled or completed events cannot be updated");
        }

        validateEventDates(request);
        validateEventConfiguration(request);

        User coordinator = validateCoordinator(
                request.getCoordinatorUserId());

        event.setEventName(request.getEventName().trim());
        event.setDescription(request.getDescription());
        event.setCategory(request.getCategory());
        event.setVenue(request.getVenue());

        event.setStartDateTime(request.getStartDateTime());
        event.setEndDateTime(request.getEndDateTime());

        event.setRegistrationStart(request.getRegistrationStart());
        event.setRegistrationEnd(request.getRegistrationEnd());

        event.setVisibility(request.getVisibility());
        event.setRegistrationType(request.getRegistrationType());

        event.setMaxParticipants(request.getMaxParticipants());
        event.setMinTeamSize(request.getMinTeamSize());
        event.setMaxTeamSize(request.getMaxTeamSize());

        event.setCoordinator(coordinator);

        CollegeEvent updatedEvent = eventRepository.save(event);

        // Replace existing targeting
        eventDepartmentRepository.deleteByEventId(eventId);
        eventStudentGroupRepository.deleteByEventId(eventId);

        saveEventTargeting(updatedEvent, request);

        return convertToResponse(updatedEvent);
    }

    // =========================================================
    // 3. VALIDATE EVENT DATES
    // =========================================================

    private void validateEventDates(EventCreateRequest request) {

        if (!request.getEndDateTime()
                .isAfter(request.getStartDateTime())) {

            throw new ValidationException(
                    "Event end time must be after start time");
        }

        if (!request.getRegistrationEnd()
                .isAfter(request.getRegistrationStart())) {

            throw new ValidationException(
                    "Registration end must be after registration start");
        }

        if (!request.getRegistrationEnd()
                .isBefore(request.getStartDateTime())) {

            throw new ValidationException(
                    "Registration must close before the event starts");
        }
    }

    // =========================================================
    // 4. VALIDATE EVENT CONFIGURATION
    // =========================================================

    private void validateEventConfiguration(
            EventCreateRequest request) {

        if (request.getMaxParticipants() != null &&
                request.getMaxParticipants() < 1) {

            throw new ValidationException(
                    "Maximum participants must be at least 1");
        }

        boolean isTeamRegistration =
                request.getRegistrationType() ==
                        EventRegistrationType.TEAM ||
                        request.getRegistrationType() ==
                                EventRegistrationType.BOTH;

        if (isTeamRegistration) {

            if (request.getMinTeamSize() == null ||
                    request.getMaxTeamSize() == null) {

                throw new ValidationException(
                        "Minimum and maximum team sizes are required");
            }

            if (request.getMinTeamSize() < 2 ||
                    request.getMaxTeamSize() <
                            request.getMinTeamSize()) {

                throw new ValidationException(
                        "Invalid team size configuration");
            }

            if (request.getMaxParticipants() != null &&
                    request.getMaxParticipants() <
                            request.getMinTeamSize()) {

                throw new ValidationException(
                        "Maximum participants cannot be less than minimum team size");
            }
        }

        if (request.getVisibility() ==
                EventVisibility.COLLEGE_WIDE) {

            if ((request.getDepartmentIds() != null &&
                    !request.getDepartmentIds().isEmpty()) ||
                    (request.getStudentGroupIds() != null &&
                            !request.getStudentGroupIds().isEmpty())) {

                throw new ValidationException(
                        "College-wide events cannot have department or group targeting");
            }
        }

        if (request.getVisibility() ==
                EventVisibility.TARGETED) {

            boolean hasDepartments =
                    request.getDepartmentIds() != null &&
                            !request.getDepartmentIds().isEmpty();

            boolean hasGroups =
                    request.getStudentGroupIds() != null &&
                            !request.getStudentGroupIds().isEmpty();

            if (!hasDepartments && !hasGroups) {

                throw new ValidationException(
                        "Targeted events require at least one department or student group");
            }
        }
    }

    // =========================================================
    // 5. VALIDATE EVENT COORDINATOR
    // =========================================================

    private User validateCoordinator(Long coordinatorUserId) {

        User coordinator = userRepository
                .findById(coordinatorUserId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Coordinator user not found"));

        if (coordinator.getRole() == Role.FACULTY) {

            Faculty faculty = facultyRepository
                    .findByUserId(coordinatorUserId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Faculty profile not found"));

            if (faculty.getStatus() != FacultyStatus.ACTIVE) {

                throw new ValidationException(
                        "Only active faculty can coordinate events");
            }

        } else if (coordinator.getRole() == Role.EMPLOYEE) {

            Employee employee = employeeRepository
                    .findByUserId(coordinatorUserId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Employee profile not found"));

            if (employee.getStatus() != EmployeeStatus.ACTIVE) {

                throw new ValidationException(
                        "Only active employees can coordinate events");
            }

        } else {

            throw new ValidationException(
                    "Coordinator must be an active faculty member or employee");
        }

        return coordinator;
    }

    // =========================================================
    // 6. SAVE EVENT TARGETING
    // =========================================================

    private void saveEventTargeting(
            CollegeEvent event,
            EventCreateRequest request) {

        if (request.getDepartmentIds() != null) {

            for (Long departmentId : request.getDepartmentIds()) {

                Department department = departmentRepository
                        .findById(departmentId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Department not found: " +
                                                departmentId));

                EventDepartment eventDepartment =
                        new EventDepartment();

                eventDepartment.setEvent(event);
                eventDepartment.setDepartment(department);

                eventDepartmentRepository.save(eventDepartment);
            }
        }

        if (request.getStudentGroupIds() != null) {

            for (Long groupId : request.getStudentGroupIds()) {

                StudentGroup studentGroup = studentGroupRepository
                        .findById(groupId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Student group not found: " +
                                                groupId));

                EventStudentGroup eventStudentGroup =
                        new EventStudentGroup();

                eventStudentGroup.setEvent(event);
                eventStudentGroup.setStudentGroup(studentGroup);

                eventStudentGroupRepository.save(
                        eventStudentGroup);
            }
        }
    }

    // =========================================================
    // 7. PUBLISH EVENT
    // =========================================================

    @Transactional
    public EventResponse publishEvent(Long eventId) {

        CollegeEvent event = eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Event not found"));

        if (event.getStatus() != EventStatus.DRAFT) {

            throw new ValidationException(
                    "Only draft events can be published");
        }

        validatePublishableEvent(event);

        event.setStatus(EventStatus.PUBLISHED);

        CollegeEvent publishedEvent =
                eventRepository.save(event);

        // Automatic event notifications
        notifyEligibleStudents(publishedEvent);

        return convertToResponse(publishedEvent);
    }

    // =========================================================
// AUTOMATIC EVENT PUBLICATION NOTIFICATIONS
// =========================================================

    private void notifyEligibleStudents(CollegeEvent event) {

        List<Long> departmentIds = eventDepartmentRepository
                .findByEventId(event.getId())
                .stream()
                .map(mapping -> mapping.getDepartment().getId())
                .toList();

        List<Long> groupIds = eventStudentGroupRepository
                .findByEventId(event.getId())
                .stream()
                .map(mapping -> mapping.getStudentGroup().getId())
                .toList();

        List<Student> students = studentRepository.findAll();

        for (Student student : students) {

            if (student.getUser() == null
                    || student.getUser().getRole() != Role.STUDENT) {
                continue;
            }

            StudentGroup group = student.getStudentGroup();

            if (group == null
                    || group.getCourse() == null
                    || group.getCourse().getDepartment() == null) {
                continue;
            }

            boolean eligible = false;

            if (event.getVisibility() == EventVisibility.COLLEGE_WIDE) {

                eligible = true;

            } else if (event.getVisibility() == EventVisibility.TARGETED) {

                Long departmentId = group.getCourse()
                        .getDepartment()
                        .getId();

                eligible = departmentIds.contains(departmentId)
                        || groupIds.contains(group.getId());
            }

            if (eligible) {

                notificationService.createNotification(
                        student.getUser().getId(),
                        "New Event Published",
                        event.getEventName()
                                + " has been published. "
                                + "Check the Events section for details.",
                        NotificationType.EVENT,
                        event.getId()
                );
            }
        }
    }

    // =========================================================
    // 8. VALIDATE PUBLISHABLE EVENT
    // =========================================================

    private void validatePublishableEvent(CollegeEvent event) {

        LocalDateTime now = LocalDateTime.now();

        if (!event.getEndDateTime().isAfter(now)) {

            throw new ValidationException(
                    "Cannot publish an event that has already ended");
        }

        if (!event.getRegistrationEnd()
                .isBefore(event.getStartDateTime())) {

            throw new ValidationException(
                    "Registration must close before the event starts");
        }

        if (event.getVisibility() ==
                EventVisibility.TARGETED) {

            boolean hasDepartments =
                    !eventDepartmentRepository
                            .findByEventId(event.getId())
                            .isEmpty();

            boolean hasGroups =
                    !eventStudentGroupRepository
                            .findByEventId(event.getId())
                            .isEmpty();

            if (!hasDepartments && !hasGroups) {

                throw new ValidationException(
                        "Targeted event must have at least one department or student group");
            }
        }
    }

    // =========================================================
    // 9. CANCEL EVENT
    // =========================================================

    @Transactional
    public EventResponse cancelEvent(Long eventId) {

        CollegeEvent event = eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Event not found"));

        if (event.getStatus() == EventStatus.CANCELLED) {

            throw new ValidationException(
                    "Event is already cancelled");
        }

        if (event.getStatus() == EventStatus.COMPLETED) {

            throw new ValidationException(
                    "Completed events cannot be cancelled");
        }

        event.setStatus(EventStatus.CANCELLED);

        CollegeEvent cancelledEvent =
                eventRepository.save(event);

        return convertToResponse(cancelledEvent);
    }

    // =========================================================
    // 10. GET EVENT BY ID
    // =========================================================

    @Transactional(readOnly = true)
    public EventResponse getEventById(Long eventId) {

        CollegeEvent event = eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Event not found"));

        return convertToResponse(event);
    }

    // =========================================================
    // 11. GET ALL EVENTS
    // =========================================================

    @Transactional(readOnly = true)
    public List<EventResponse> getAllEvents() {

        return eventRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }


    @Transactional(readOnly = true)
    public List<EventResponse> getVisibleEventsForStudent(Long userId) {

        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Student profile not found"));

        if (student.getStudentGroup() == null ||
                student.getStudentGroup().getCourse() == null ||
                student.getStudentGroup().getCourse().getDepartment() == null) {

            throw new ValidationException(
                    "Student group, course or department is not assigned");
        }

        Long studentGroupId = student.getStudentGroup().getId();

        Long departmentId = student.getStudentGroup()
                .getCourse()
                .getDepartment()
                .getId();

        return eventRepository.findVisibleEventsForStudent(
                        EventStatus.PUBLISHED,
                        EventVisibility.COLLEGE_WIDE,
                        EventVisibility.TARGETED,
                        departmentId,
                        studentGroupId
                )
                .stream()
                .map(this::convertToResponse)
                .toList();
    }


    // =========================================================
    // 12. GET EVENTS BY STATUS
    // =========================================================

    @Transactional(readOnly = true)
    public List<EventResponse> getEventsByStatus(
            EventStatus status) {

        return eventRepository.findByStatus(status)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // =========================================================
    // 13. GET EVENTS BY CATEGORY
    // =========================================================

    @Transactional(readOnly = true)
    public List<EventResponse> getEventsByCategory(
            EventCategory category) {

        return eventRepository.findByCategory(category)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // =========================================================
    // 14. GET EVENTS BY STATUS AND CATEGORY
    // =========================================================

    @Transactional(readOnly = true)
    public List<EventResponse> getEventsByStatusAndCategory(
            EventStatus status,
            EventCategory category) {

        return eventRepository
                .findByStatusAndCategory(status, category)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // =========================================================
    // 15. CONVERT ENTITY TO RESPONSE DTO
    // =========================================================

    private EventResponse convertToResponse(
            CollegeEvent event) {

        EventResponse response = new EventResponse();

        response.setId(event.getId());
        response.setEventName(event.getEventName());
        response.setDescription(event.getDescription());
        response.setCategory(event.getCategory());
        response.setVenue(event.getVenue());

        response.setStartDateTime(event.getStartDateTime());
        response.setEndDateTime(event.getEndDateTime());

        response.setRegistrationStart(
                event.getRegistrationStart());

        response.setRegistrationEnd(
                event.getRegistrationEnd());

        response.setVisibility(event.getVisibility());
        response.setRegistrationType(
                event.getRegistrationType());

        response.setStatus(event.getStatus());

        response.setMaxParticipants(
                event.getMaxParticipants());

        response.setMinTeamSize(event.getMinTeamSize());
        response.setMaxTeamSize(event.getMaxTeamSize());

        if (event.getCoordinator() != null) {

            response.setCoordinatorUserId(
                    event.getCoordinator().getId());

            response.setCoordinatorName(
                    getCoordinatorName(event.getCoordinator()));
        }

        if (event.getCreatedBy() != null) {

            response.setCreatedByUserId(
                    event.getCreatedBy().getId());
        }

        List<Long> departmentIds = new ArrayList<>();

        for (EventDepartment mapping :
                eventDepartmentRepository.findByEventId(
                        event.getId())) {

            departmentIds.add(
                    mapping.getDepartment().getId());
        }

        response.setDepartmentIds(departmentIds);

        List<Long> groupIds = new ArrayList<>();

        for (EventStudentGroup mapping :
                eventStudentGroupRepository.findByEventId(
                        event.getId())) {

            groupIds.add(
                    mapping.getStudentGroup().getId());
        }

        response.setStudentGroupIds(groupIds);

        response.setCreatedAt(event.getCreatedAt());
        response.setUpdatedAt(event.getUpdatedAt());

        return response;
    }

    // =========================================================
    // 16. GET COORDINATOR NAME
    // =========================================================

    private String getCoordinatorName(User coordinator) {

        if (coordinator.getRole() == Role.FACULTY) {

            return facultyRepository
                    .findByUserId(coordinator.getId())
                    .map(Faculty::getName)
                    .orElse(null);
        }

        if (coordinator.getRole() == Role.EMPLOYEE) {

            return employeeRepository
                    .findByUserId(coordinator.getId())
                    .map(Employee::getName)
                    .orElse(null);
        }

        return null;
    }
}
