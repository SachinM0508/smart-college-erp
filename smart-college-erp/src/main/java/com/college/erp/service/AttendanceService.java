
package com.college.erp.service;

import com.college.erp.dto.AttendanceCreateRequest;
import com.college.erp.dto.AttendanceResponse;
import com.college.erp.entity.*;
import com.college.erp.repository.*;
import com.college.erp.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AttendanceService {
    private final NotificationService notificationService;
    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final StudentGroupRepository studentGroupRepository;
    private final AcademicYearRepository academicYearRepository;
    private final FacultyRepository facultyRepository;
    private final TeachingAssignmentRepository teachingAssignmentRepository;
    private final UserRepository userRepository;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            StudentRepository studentRepository,
            SubjectRepository subjectRepository,
            StudentGroupRepository studentGroupRepository,
            AcademicYearRepository academicYearRepository,
            FacultyRepository facultyRepository,
            TeachingAssignmentRepository teachingAssignmentRepository,
            UserRepository userRepository,
            NotificationService notificationService) {

        this.attendanceRepository = attendanceRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.studentGroupRepository = studentGroupRepository;
        this.academicYearRepository = academicYearRepository;
        this.facultyRepository = facultyRepository;
        this.teachingAssignmentRepository = teachingAssignmentRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    // ==========================================
    // CREATE ATTENDANCE
    // ==========================================

    @Transactional
    public AttendanceResponse createAttendance(
            AttendanceCreateRequest request) {

        // Prevent duplicate attendance for the same student,
        // subject and date.
        if (attendanceRepository
                .existsByStudentIdAndSubjectIdAndAttendanceDate(
                        request.getStudentId(),
                        request.getSubjectId(),
                        request.getAttendanceDate())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Attendance already exists for this student, subject and date"
            );
        }

        // Fetch student.
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        // Fetch subject.
        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() ->
                        new RuntimeException("Subject not found"));

        // Fetch student group.
        StudentGroup studentGroup =
                studentGroupRepository.findById(request.getStudentGroupId())
                        .orElseThrow(() ->
                                new RuntimeException("Student group not found"));

        // Fetch academic year.
        AcademicYear academicYear =
                academicYearRepository.findById(request.getAcademicYearId())
                        .orElseThrow(() ->
                                new RuntimeException("Academic year not found"));

        // Get authenticated user.
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new RuntimeException("User is not authenticated");
        }

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Logged-in user not found"));

        // Find faculty profile linked to the authenticated user.
        Faculty faculty =
                facultyRepository.findByUserId(user.getId())
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Faculty profile not found for logged-in user"));

        // Validate student belongs to selected group.
        if (student.getStudentGroup() == null ||
                !student.getStudentGroup().getId()
                        .equals(studentGroup.getId())) {

            throw new RuntimeException(
                    "Student does not belong to the selected student group");
        }

        // Validate subject belongs to the same course.
        if (!subject.getCourse().getId()
                .equals(studentGroup.getCourse().getId())) {

            throw new RuntimeException(
                    "Subject does not belong to the selected course");
        }

        // Validate subject belongs to the same semester.
        if (!subject.getSemester().getId()
                .equals(studentGroup.getSemester().getId())) {

            throw new RuntimeException(
                    "Subject does not belong to the selected semester");
        }

        // Validate faculty teaching assignment.
        boolean assigned =
                teachingAssignmentRepository
                        .existsByFacultyIdAndSubjectIdAndStudentGroupIdAndAcademicYearId(
                                faculty.getId(),
                                subject.getId(),
                                studentGroup.getId(),
                                academicYear.getId());

        if (!assigned) {
            throw new RuntimeException(
                    "Faculty is not assigned to this subject and student group");
        }

        // Create attendance record.
        Attendance attendance = new Attendance();

        attendance.setStudent(student);
        attendance.setSubject(subject);
        attendance.setStudentGroup(studentGroup);
        attendance.setAcademicYear(academicYear);
        attendance.setAttendanceDate(request.getAttendanceDate());
        attendance.setStatus(request.getStatus());

        // Faculty is taken from the authenticated user.
        attendance.setMarkedByFaculty(faculty);

        Attendance savedAttendance =
                attendanceRepository.save(attendance);

        notifyAbsentStudent(savedAttendance);

        return convertToResponse(savedAttendance);
    }


    // ==========================================
    // UPDATE ATTENDANCE
    // ==========================================

    @Transactional
    public AttendanceResponse updateAttendance(
            Long id,
            AttendanceCreateRequest request) {

        Attendance attendance =
                attendanceRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException("Attendance not found"));

        // Check duplicate attendance, excluding current record.
        if (attendanceRepository
                .existsByStudentIdAndSubjectIdAndAttendanceDateAndIdNot(
                        request.getStudentId(),
                        request.getSubjectId(),
                        request.getAttendanceDate(),
                        id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Attendance already exists for this student, subject and date"
            );
        }

        Student student =
                studentRepository.findById(request.getStudentId())
                        .orElseThrow(() ->
                                new RuntimeException("Student not found"));

        Subject subject =
                subjectRepository.findById(request.getSubjectId())
                        .orElseThrow(() ->
                                new RuntimeException("Subject not found"));

        StudentGroup studentGroup =
                studentGroupRepository.findById(request.getStudentGroupId())
                        .orElseThrow(() ->
                                new RuntimeException("Student group not found"));

        AcademicYear academicYear =
                academicYearRepository.findById(request.getAcademicYearId())
                        .orElseThrow(() ->
                                new RuntimeException("Academic year not found"));

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new RuntimeException("User is not authenticated");
        }

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Logged-in user not found"));

        Faculty faculty =
                facultyRepository.findByUserId(user.getId())
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Faculty profile not found for logged-in user"));

        // Student must belong to selected group.
        if (student.getStudentGroup() == null ||
                !student.getStudentGroup().getId()
                        .equals(studentGroup.getId())) {

            throw new RuntimeException(
                    "Student does not belong to the selected student group");
        }

        // Subject must belong to selected course.
        if (!subject.getCourse().getId()
                .equals(studentGroup.getCourse().getId())) {

            throw new RuntimeException(
                    "Subject does not belong to the selected course");
        }

        // Subject must belong to selected semester.
        if (!subject.getSemester().getId()
                .equals(studentGroup.getSemester().getId())) {

            throw new RuntimeException(
                    "Subject does not belong to the selected semester");
        }

        // Faculty must be assigned to this subject and group.
        boolean assigned =
                teachingAssignmentRepository
                        .existsByFacultyIdAndSubjectIdAndStudentGroupIdAndAcademicYearId(
                                faculty.getId(),
                                subject.getId(),
                                studentGroup.getId(),
                                academicYear.getId());

        if (!assigned) {
            throw new RuntimeException(
                    "Faculty is not assigned to this subject and student group");
        }

        // Update attendance.
        boolean absenceChanged =
                attendance.getStatus() != AttendanceStatus.ABSENT
                        || !java.util.Objects.equals(
                        attendance.getStudent().getId(),
                        student.getId())
                        || !java.util.Objects.equals(
                        attendance.getSubject().getId(),
                        subject.getId())
                        || !java.util.Objects.equals(
                        attendance.getAttendanceDate(),
                        request.getAttendanceDate());


        // Record faculty who performed the latest update.
        attendance.setMarkedByFaculty(faculty);

        Attendance updatedAttendance =
                attendanceRepository.save(attendance);

        if (absenceChanged) {
            notifyAbsentStudent(updatedAttendance);
        }

        return convertToResponse(updatedAttendance);
    }

    // ==========================================
    // DELETE ATTENDANCE
    // ==========================================

    @Transactional
    public void deleteAttendance(Long id) {

        Attendance attendance =
                attendanceRepository.findById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Attendance not found"
                                ));

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new RuntimeException("User is not authenticated");
        }

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Logged-in user not found"));

        Faculty faculty =
                facultyRepository.findByUserId(user.getId())
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Faculty profile not found for logged-in user"));

        // Get attendance subject, group and academic year.
        Subject subject = attendance.getSubject();
        StudentGroup studentGroup = attendance.getStudentGroup();
        AcademicYear academicYear = attendance.getAcademicYear();

        // Verify faculty teaching assignment.
        boolean assigned =
                teachingAssignmentRepository
                        .existsByFacultyIdAndSubjectIdAndStudentGroupIdAndAcademicYearId(
                                faculty.getId(),
                                subject.getId(),
                                studentGroup.getId(),
                                academicYear.getId());

        if (!assigned) {
            throw new RuntimeException(
                    "Faculty is not assigned to this attendance record");
        }

        attendanceRepository.delete(attendance);
    }

    // ==========================================
    // READ ATTENDANCE
    // ==========================================

    // ADMIN: All attendance
    // FACULTY: Only assigned attendance
    // STUDENT: Only own attendance

    public List<AttendanceResponse> getAllAttendance() {

        return filterVisibleAttendance(attendanceRepository.findAll())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get individual attendance record.
    public AttendanceResponse getAttendanceById(Long id) {

        Attendance attendance =
                attendanceRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Attendance not found with ID: " + id));

        validateAttendanceReadAccess(attendance);

        return convertToResponse(attendance);
    }

    // Get attendance by student.
    public List<AttendanceResponse> getAttendanceByStudent(
            Long studentId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        // Students can request only their own student ID.
        if (hasRole(authentication, "STUDENT")) {

            Student currentStudent = getCurrentStudent();

            if (!currentStudent.getId().equals(studentId)) {
                throw new AccessDeniedException(
                        "You can only view your own attendance");
            }
        }

        return filterVisibleAttendance(
                attendanceRepository.findByStudentId(studentId))
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get attendance by subject.
    public List<AttendanceResponse> getAttendanceBySubject(
            Long subjectId) {

        return filterVisibleAttendance(
                attendanceRepository.findBySubjectId(subjectId))
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get attendance by student group.
    public List<AttendanceResponse> getAttendanceByGroup(
            Long studentGroupId) {

        return filterVisibleAttendance(
                attendanceRepository.findByStudentGroupId(studentGroupId))
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // ==========================================
    // AUTHORIZATION HELPER METHODS
    // ==========================================

    private boolean hasRole(
            Authentication authentication,
            String role) {

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            return false;
        }

        return authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_" + role));
    }

    // Get currently authenticated User.
    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new AccessDeniedException(
                    "User is not authenticated");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "User account not found"));
    }

    // Get currently authenticated Student.
    private Student getCurrentStudent() {

        return studentRepository.findByUserId(getCurrentUser().getId())
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Student profile not found"));
    }

    // Get currently authenticated Faculty.
    private Faculty getCurrentFaculty() {

        return facultyRepository.findByUserId(getCurrentUser().getId())
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Faculty profile not found"));
    }

    // Check access to one attendance record.
    private void validateAttendanceReadAccess(
            Attendance attendance) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        // ADMIN can view all attendance.
        if (hasRole(authentication, "ADMIN")) {
            return;
        }

        // STUDENT can view only their own attendance.
        if (hasRole(authentication, "STUDENT")) {

            Student student = getCurrentStudent();

            if (student.getId().equals(
                    attendance.getStudent().getId())) {
                return;
            }
        }

        // FACULTY can view attendance only for assigned
        // subject, group and academic year.
        if (hasRole(authentication, "FACULTY")) {

            Faculty faculty = getCurrentFaculty();

            boolean assigned =
                    teachingAssignmentRepository
                            .existsByFacultyIdAndSubjectIdAndStudentGroupIdAndAcademicYearId(
                                    faculty.getId(),
                                    attendance.getSubject().getId(),
                                    attendance.getStudentGroup().getId(),
                                    attendance.getAcademicYear().getId());

            if (assigned) {
                return;
            }
        }

        throw new AccessDeniedException(
                "You are not authorized to view this attendance record");
    }

    // Filter attendance records according to authenticated role.
    private List<Attendance> filterVisibleAttendance(
            List<Attendance> attendanceList) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        // ADMIN can view all records.
        if (hasRole(authentication, "ADMIN")) {
            return attendanceList;
        }

        // STUDENT can view only their own records.
        if (hasRole(authentication, "STUDENT")) {

            Student student = getCurrentStudent();

            return attendanceList.stream()
                    .filter(attendance ->
                            attendance.getStudent().getId()
                                    .equals(student.getId()))
                    .toList();
        }

        // FACULTY can view only assigned records.
        if (hasRole(authentication, "FACULTY")) {

            Faculty faculty = getCurrentFaculty();

            return attendanceList.stream()
                    .filter(attendance ->
                            teachingAssignmentRepository
                                    .existsByFacultyIdAndSubjectIdAndStudentGroupIdAndAcademicYearId(
                                            faculty.getId(),
                                            attendance.getSubject().getId(),
                                            attendance.getStudentGroup().getId(),
                                            attendance.getAcademicYear().getId()))
                    .toList();
        }

        throw new AccessDeniedException(
                "You are not authorized to view attendance");
    }

    // ==========================================
    // ENTITY TO RESPONSE CONVERSION
    // ==========================================

    private AttendanceResponse convertToResponse(
            Attendance attendance) {

        AttendanceResponse response =
                new AttendanceResponse();

        response.setId(attendance.getId());

        // Student details.
        Student student = attendance.getStudent();

        response.setStudentId(student.getId());
        response.setStudentCode(student.getStudentId());
        response.setStudentName(student.getName());

        // Subject details.
        Subject subject = attendance.getSubject();

        response.setSubjectId(subject.getId());
        response.setSubjectCode(subject.getSubjectCode());
        response.setSubjectName(subject.getSubjectName());

        // Student group details.
        StudentGroup group = attendance.getStudentGroup();

        response.setStudentGroupId(group.getId());
        response.setStudentGroupName(group.getGroupName());

        if (group.getSection() != null) {
            response.setSectionName(
                    group.getSection().getName());
        }

        // Academic year details.
        AcademicYear academicYear = attendance.getAcademicYear();

        response.setAcademicYearId(academicYear.getId());
        response.setAcademicYear(academicYear.getYear());

        // Attendance details.
        response.setAttendanceDate(
                attendance.getAttendanceDate());

        response.setStatus(
                attendance.getStatus());

        // Faculty details.
        Faculty faculty = attendance.getMarkedByFaculty();

        response.setFacultyId(faculty.getId());
        response.setFacultyCode(faculty.getFacultyId());
        response.setFacultyName(faculty.getName());

        return response;
    }
    private void notifyAbsentStudent(Attendance attendance) {

        if (attendance.getStatus() != AttendanceStatus.ABSENT) {
            return;
        }

        Student student = attendance.getStudent();

        if (student == null || student.getUser() == null) {
            return;
        }

        notificationService.createNotification(
                student.getUser().getId(),
                "Attendance Alert",
                "You were marked absent for "
                        + attendance.getSubject().getSubjectName()
                        + " on "
                        + attendance.getAttendanceDate() + ".",
                NotificationType.ATTENDANCE,
                attendance.getId()
        );
    }
}
