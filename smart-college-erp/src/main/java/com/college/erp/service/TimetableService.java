package com.college.erp.service;

import com.college.erp.dto.TimetableCreateRequest;
import com.college.erp.dto.TimetableResponse;
import com.college.erp.entity.*;
import com.college.erp.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TimetableService {

    private final TimetableRepository timetableRepository;
    private final StudentGroupRepository studentGroupRepository;
    private final SubjectRepository subjectRepository;
    private final FacultyRepository facultyRepository;
    private final AcademicYearRepository academicYearRepository;
    private final TeachingAssignmentRepository teachingAssignmentRepository;
    private final StudentRepository studentRepository;
    private final NotificationService notificationService;

    public TimetableService(
            TimetableRepository timetableRepository,
            StudentGroupRepository studentGroupRepository,
            SubjectRepository subjectRepository,
            FacultyRepository facultyRepository,
            AcademicYearRepository academicYearRepository,
            TeachingAssignmentRepository teachingAssignmentRepository,
            StudentRepository studentRepository,
            NotificationService notificationService) {

        this.timetableRepository = timetableRepository;
        this.studentGroupRepository = studentGroupRepository;
        this.subjectRepository = subjectRepository;
        this.facultyRepository = facultyRepository;
        this.academicYearRepository = academicYearRepository;
        this.teachingAssignmentRepository = teachingAssignmentRepository;
        this.studentRepository = studentRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public TimetableResponse createTimetable(TimetableCreateRequest request) {

        validateRequest(request);

        StudentGroup studentGroup = studentGroupRepository.findById(request.getStudentGroupId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Student group not found"));

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Subject not found"));

        Faculty faculty = facultyRepository.findById(request.getFacultyId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Faculty not found"));

        AcademicYear academicYear = academicYearRepository.findById(request.getAcademicYearId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Academic year not found"));

        validateAcademicStructure(
                studentGroup,
                subject,
                academicYear
        );

        validateTeachingAssignment(
                faculty,
                subject,
                studentGroup,
                academicYear
        );

        validateGroupPeriodConflict(
                studentGroup,
                academicYear,
                request.getDayOfWeek(),
                request.getPeriodNumber(),
                null
        );

        validateFacultyTimeConflict(
                faculty,
                academicYear,
                request.getDayOfWeek(),
                request.getStartTime(),
                request.getEndTime(),
                null
        );

        Timetable timetable = new Timetable();

        timetable.setStudentGroup(studentGroup);
        timetable.setSubject(subject);
        timetable.setFaculty(faculty);
        timetable.setAcademicYear(academicYear);
        timetable.setDayOfWeek(request.getDayOfWeek().toUpperCase());
        timetable.setPeriodNumber(request.getPeriodNumber());
        timetable.setStartTime(request.getStartTime());
        timetable.setEndTime(request.getEndTime());
        timetable.setRoom(request.getRoom());

        Timetable savedTimetable =
                timetableRepository.save(timetable);

        notifyTimetableUsers(
                savedTimetable, "Created", null, null);

        return convertToResponse(savedTimetable);
    }

    public List<TimetableResponse> getAllTimetables() {
        return timetableRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public TimetableResponse getTimetableById(Long id) {

        Timetable timetable = timetableRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Timetable entry not found"));

        return convertToResponse(timetable);
    }

    public List<TimetableResponse> getByStudentGroup(Long studentGroupId) {
        return timetableRepository.findByStudentGroupId(studentGroupId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public List<TimetableResponse> getByFaculty(Long facultyId) {
        return timetableRepository.findByFacultyId(facultyId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public List<TimetableResponse> getBySubject(Long subjectId) {
        return timetableRepository.findBySubjectId(subjectId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public List<TimetableResponse> getByAcademicYear(Long academicYearId) {
        return timetableRepository.findByAcademicYearId(academicYearId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public List<TimetableResponse> getByDay(String dayOfWeek) {
        return timetableRepository.findByDayOfWeek(dayOfWeek.toUpperCase())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional
    public TimetableResponse updateTimetable(
            Long id,
            TimetableCreateRequest request) {

        validateRequest(request);

        Timetable timetable = timetableRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Timetable entry not found"));

        StudentGroup studentGroup = studentGroupRepository.findById(request.getStudentGroupId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Student group not found"));

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Subject not found"));

        Faculty faculty = facultyRepository.findById(request.getFacultyId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Faculty not found"));

        AcademicYear academicYear = academicYearRepository.findById(request.getAcademicYearId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Academic year not found"));

        validateAcademicStructure(
                studentGroup,
                subject,
                academicYear
        );

        validateTeachingAssignment(
                faculty,
                subject,
                studentGroup,
                academicYear
        );

        validateGroupPeriodConflict(
                studentGroup,
                academicYear,
                request.getDayOfWeek(),
                request.getPeriodNumber(),
                id
        );

        validateFacultyTimeConflict(
                faculty,
                academicYear,
                request.getDayOfWeek(),
                request.getStartTime(),
                request.getEndTime(),
                id
        );
        StudentGroup previousGroup = timetable.getStudentGroup();
        Faculty previousFaculty = timetable.getFaculty();

        boolean changed =
                !previousGroup.getId().equals(studentGroup.getId())
                        || !previousFaculty.getId().equals(faculty.getId())
                        || !timetable.getSubject().getId().equals(subject.getId())
                        || !timetable.getAcademicYear().getId()
                        .equals(academicYear.getId())
                        || !timetable.getDayOfWeek()
                        .equalsIgnoreCase(request.getDayOfWeek())
                        || !java.util.Objects.equals(
                        timetable.getPeriodNumber(),
                        request.getPeriodNumber())
                        || !java.util.Objects.equals(
                        timetable.getStartTime(),
                        request.getStartTime())
                        || !java.util.Objects.equals(
                        timetable.getEndTime(),
                        request.getEndTime())
                        || !java.util.Objects.equals(
                        timetable.getRoom(),
                        request.getRoom());
        timetable.setStudentGroup(studentGroup);
        timetable.setSubject(subject);
        timetable.setFaculty(faculty);
        timetable.setAcademicYear(academicYear);
        timetable.setDayOfWeek(request.getDayOfWeek().toUpperCase());
        timetable.setPeriodNumber(request.getPeriodNumber());
        timetable.setStartTime(request.getStartTime());
        timetable.setEndTime(request.getEndTime());
        timetable.setRoom(request.getRoom());

        Timetable updatedTimetable =
                timetableRepository.save(timetable);

        if (changed) {

            notifyTimetableUsers(
                    updatedTimetable,
                    "Updated",
                    previousGroup,
                    previousFaculty
            );
        }

        return convertToResponse(updatedTimetable);
    }

    @Transactional
    public void deleteTimetable(Long id) {

        Timetable timetable = timetableRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Timetable entry not found"));

        notifyTimetableUsers(
                timetable, "Removed", null, null);

        timetableRepository.delete(timetable);
    }

    private void validateRequest(TimetableCreateRequest request) {

        if (request.getStudentGroupId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Student group is required");
        }

        if (request.getSubjectId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Subject is required");
        }

        if (request.getFacultyId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Faculty is required");
        }

        if (request.getAcademicYearId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Academic year is required");
        }

        if (request.getDayOfWeek() == null ||
                request.getDayOfWeek().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Day of week is required");
        }

        if (request.getPeriodNumber() == null ||
                request.getPeriodNumber() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Period number must be greater than 0");
        }

        if (request.getStartTime() == null ||
                request.getEndTime() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Start time and end time are required");
        }

        if (!request.getEndTime().isAfter(request.getStartTime())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End time must be after start time");
        }

        if (request.getDayOfWeek().trim().equalsIgnoreCase("SUNDAY")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Timetable cannot be created for Sunday");
        }
    }

    private void validateAcademicStructure(
            StudentGroup studentGroup,
            Subject subject,
            AcademicYear academicYear) {

        if (!studentGroup.getCourse().getId()
                .equals(subject.getCourse().getId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Subject does not belong to the student group's course");
        }

        if (!studentGroup.getSemester().getId()
                .equals(subject.getSemester().getId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Subject does not belong to the student group's semester");
        }

        if (!studentGroup.getAcademicYear().getId()
                .equals(academicYear.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student group does not belong to the selected academic year");
        }
    }

    private void validateTeachingAssignment(
            Faculty faculty,
            Subject subject,
            StudentGroup studentGroup,
            AcademicYear academicYear) {

        boolean assigned =
                teachingAssignmentRepository
                        .existsByFacultyIdAndSubjectIdAndStudentGroupIdAndAcademicYearId(
                                faculty.getId(),
                                subject.getId(),
                                studentGroup.getId(),
                                academicYear.getId()
                        );

        if (!assigned) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Faculty is not assigned to this subject and student group");
        }
    }

    private void validateGroupPeriodConflict(
            StudentGroup studentGroup,
            AcademicYear academicYear,
            String dayOfWeek,
            Integer periodNumber,
            Long currentId) {

        boolean exists;

        if (currentId == null) {

            exists =
                    timetableRepository
                            .existsByStudentGroupIdAndAcademicYearIdAndDayOfWeekAndPeriodNumber(
                                    studentGroup.getId(),
                                    academicYear.getId(),
                                    dayOfWeek.toUpperCase(),
                                    periodNumber
                            );

        } else {

            exists =
                    timetableRepository
                            .existsByStudentGroupIdAndAcademicYearIdAndDayOfWeekAndPeriodNumberAndIdNot(
                                    studentGroup.getId(),
                                    academicYear.getId(),
                                    dayOfWeek.toUpperCase(),
                                    periodNumber,
                                    currentId
                            );
        }

        if (exists) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This student group already has a timetable entry for this period");
        }
    }

    private void validateFacultyTimeConflict(
            Faculty faculty,
            AcademicYear academicYear,
            String dayOfWeek,
            java.time.LocalTime startTime,
            java.time.LocalTime endTime,
            Long currentId) {

        List<Timetable> facultyTimetables =
                timetableRepository.findByFacultyId(faculty.getId());

        for (Timetable existing : facultyTimetables) {

            if (!existing.getAcademicYear().getId()
                    .equals(academicYear.getId())) {
                continue;
            }

            if (!existing.getDayOfWeek()
                    .equalsIgnoreCase(dayOfWeek)) {
                continue;
            }

            if (currentId != null &&
                    existing.getId().equals(currentId)) {
                continue;
            }

            boolean overlaps =
                    startTime.isBefore(existing.getEndTime()) &&
                            endTime.isAfter(existing.getStartTime());

            if (overlaps) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Faculty already has a class during this time");
            }
        }
    }

    private TimetableResponse convertToResponse(Timetable timetable) {

        TimetableResponse response = new TimetableResponse();

        response.setId(timetable.getId());

        response.setStudentGroupId(
                timetable.getStudentGroup().getId());

        response.setStudentGroupName(
                timetable.getStudentGroup().getGroupName());

        response.setSectionName(
                timetable.getStudentGroup().getSection().getName());

        response.setSubjectId(
                timetable.getSubject().getId());

        response.setSubjectCode(
                timetable.getSubject().getSubjectCode());

        response.setSubjectName(
                timetable.getSubject().getSubjectName());

        response.setFacultyId(
                timetable.getFaculty().getId());

        response.setFacultyCode(
                timetable.getFaculty().getFacultyId());

        response.setFacultyName(
                timetable.getFaculty().getName());

        response.setAcademicYearId(
                timetable.getAcademicYear().getId());

        response.setAcademicYear(
                timetable.getAcademicYear().getYear());

        response.setDayOfWeek(
                timetable.getDayOfWeek());

        response.setPeriodNumber(
                timetable.getPeriodNumber());

        response.setStartTime(
                timetable.getStartTime());

        response.setEndTime(
                timetable.getEndTime());

        response.setRoom(
                timetable.getRoom());

        return response;
    }
    private void notifyTimetableUsers(
            Timetable timetable,
            String action,
            StudentGroup previousGroup,
            Faculty previousFaculty) {

        String title = "Timetable " + action;

        String message = "A timetable entry has been "
                + action.toLowerCase(java.util.Locale.ROOT)
                + ". Please check your latest timetable.";

        java.util.Set<Long> recipientIds =
                new java.util.HashSet<>();

        for (Student student : studentRepository.findAll()) {

            if (student.getUser() == null
                    || student.getStudentGroup() == null) {
                continue;
            }

            Long groupId = student.getStudentGroup().getId();

            boolean affected =
                    groupId.equals(timetable.getStudentGroup().getId())
                            || (previousGroup != null
                            && groupId.equals(previousGroup.getId()));

            if (affected) {
                recipientIds.add(student.getUser().getId());
            }
        }

        Faculty faculty = timetable.getFaculty();

        if (faculty != null && faculty.getUser() != null) {
            recipientIds.add(faculty.getUser().getId());
        }

        if (previousFaculty != null
                && previousFaculty.getUser() != null) {

            recipientIds.add(previousFaculty.getUser().getId());
        }

        for (Long userId : recipientIds) {

            notificationService.createNotification(
                    userId,
                    title,
                    message,
                    NotificationType.TIMETABLE,
                    timetable.getId()
            );
        }
    }
}