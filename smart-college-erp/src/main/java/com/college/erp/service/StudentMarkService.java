package com.college.erp.service;

import com.college.erp.dto.StudentMarkCreateRequest;
import com.college.erp.dto.StudentMarkResponse;
import com.college.erp.entity.*;
import com.college.erp.repository.ExamRepository;
import com.college.erp.repository.FacultyRepository;
import com.college.erp.repository.StudentMarkRepository;
import com.college.erp.repository.StudentRepository;
import com.college.erp.repository.SubjectRepository;
import com.college.erp.repository.TeachingAssignmentRepository;
import com.college.erp.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class StudentMarkService {

    private final StudentMarkRepository studentMarkRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final ExamRepository examRepository;
    private final TeachingAssignmentRepository teachingAssignmentRepository;
    private final UserRepository userRepository;
    private final FacultyRepository facultyRepository;

    public StudentMarkService(
            StudentMarkRepository studentMarkRepository,
            StudentRepository studentRepository,
            SubjectRepository subjectRepository,
            ExamRepository examRepository,
            TeachingAssignmentRepository teachingAssignmentRepository,
            UserRepository userRepository,
            FacultyRepository facultyRepository
    ) {
        this.studentMarkRepository = studentMarkRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.examRepository = examRepository;
        this.teachingAssignmentRepository = teachingAssignmentRepository;
        this.userRepository = userRepository;
        this.facultyRepository = facultyRepository;
    }

    // =========================
    // CREATE MARK
    // =========================

    public StudentMarkResponse createMark(
            StudentMarkCreateRequest request) {

        Student student = getStudent(request.getStudentId());
        Subject subject = getSubject(request.getSubjectId());
        Exam exam = getExam(request.getExamId());

        validateMarkRequest(request);
        validateStudentAndSubject(student, subject, exam);
        validateFacultyTeachingAssignment(subject, exam);

        if (studentMarkRepository
                .existsByStudentIdAndSubjectIdAndExamId(
                        student.getId(),
                        subject.getId(),
                        exam.getId()
                )) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Marks already exist for this student, subject and exam"
            );
        }

        Integer maxMarks = exam.getMaxMarks();

        if (request.getMarksObtained() > maxMarks) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Marks obtained cannot be greater than maximum marks"
            );
        }

        StudentMark studentMark = new StudentMark();

        studentMark.setStudent(student);
        studentMark.setSubject(subject);
        studentMark.setExam(exam);
        studentMark.setMarksObtained(request.getMarksObtained());
        studentMark.setMaxMarks(maxMarks);

        calculateResult(studentMark);

        return convertToResponse(
                studentMarkRepository.save(studentMark)
        );
    }

    // =========================
    // GET ALL MARKS
    // =========================

    public List<StudentMarkResponse> getAllMarks() {

        return studentMarkRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // =========================
    // GET MARK BY ID
    // =========================

    public StudentMarkResponse getMarkById(Long id) {

        StudentMark studentMark = studentMarkRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student marks not found"
                ));

        return convertToResponse(studentMark);
    }

    // =========================
    // GET MARKS BY STUDENT
    // =========================

    public List<StudentMarkResponse> getMarksByStudent(
            Long studentId) {

        return studentMarkRepository.findByStudentId(studentId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // =========================
    // GET MARKS BY SUBJECT
    // =========================

    public List<StudentMarkResponse> getMarksBySubject(
            Long subjectId) {

        return studentMarkRepository.findBySubjectId(subjectId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // =========================
    // GET MARKS BY EXAM
    // =========================

    public List<StudentMarkResponse> getMarksByExam(
            Long examId) {

        return studentMarkRepository.findByExamId(examId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // =========================
    // GET MARKS BY STUDENT + EXAM
    // =========================

    public List<StudentMarkResponse> getMarksByStudentAndExam(
            Long studentId,
            Long examId) {

        return studentMarkRepository
                .findByStudentIdAndExamId(studentId, examId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // =========================
    // UPDATE MARK
    // =========================

    public StudentMarkResponse updateMark(
            Long id,
            StudentMarkCreateRequest request) {

        StudentMark studentMark = studentMarkRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student marks not found"
                ));

        Student student = getStudent(request.getStudentId());
        Subject subject = getSubject(request.getSubjectId());
        Exam exam = getExam(request.getExamId());

        validateMarkRequest(request);
        validateStudentAndSubject(student, subject, exam);
        validateFacultyTeachingAssignment(subject, exam);

        if (studentMarkRepository
                .existsByStudentIdAndSubjectIdAndExamIdAndIdNot(
                        student.getId(),
                        subject.getId(),
                        exam.getId(),
                        id
                )) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Marks already exist for this student, subject and exam"
            );
        }

        if (request.getMarksObtained() > exam.getMaxMarks()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Marks obtained cannot be greater than maximum marks"
            );
        }

        studentMark.setStudent(student);
        studentMark.setSubject(subject);
        studentMark.setExam(exam);
        studentMark.setMarksObtained(request.getMarksObtained());
        studentMark.setMaxMarks(exam.getMaxMarks());

        calculateResult(studentMark);

        return convertToResponse(
                studentMarkRepository.save(studentMark)
        );
    }

    // =========================
    // DELETE MARK
    // =========================

    public void deleteMark(Long id) {

        StudentMark studentMark =
                studentMarkRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Student marks not found"
                        ));

        validateFacultyTeachingAssignment(
                studentMark.getSubject(),
                studentMark.getExam()
        );

        studentMarkRepository.delete(studentMark);
    }

    // =========================
    // GET STUDENT
    // =========================

    private Student getStudent(Long studentId) {

        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"
                ));
    }

    // =========================
    // GET SUBJECT
    // =========================

    private Subject getSubject(Long subjectId) {

        return subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Subject not found"
                ));
    }

    // =========================
    // GET EXAM
    // =========================

    private Exam getExam(Long examId) {

        return examRepository.findById(examId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Exam not found"
                ));
    }

    // =========================
    // FACULTY AUTHORIZATION
    // =========================

    private void validateFacultyTeachingAssignment(
            Subject subject,
            Exam exam) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User is not authenticated"
            );
        }

        /*
         * ADMIN is allowed to manage marks without
         * requiring a teaching assignment.
         */
        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );

        if (isAdmin) {
            return;
        }

        /*
         * Only Faculty should reach this point.
         */
        boolean isFaculty = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_FACULTY")
                );

        if (!isFaculty) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only faculty can manage student marks"
            );
        }

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated user not found"
                ));

        Faculty faculty = facultyRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Faculty profile not found"
                ));

        boolean assigned =
                teachingAssignmentRepository
                        .existsByFacultyIdAndSubjectIdAndStudentGroupIdAndAcademicYearId(
                                faculty.getId(),
                                subject.getId(),
                                exam.getStudentGroup().getId(),
                                exam.getAcademicYear().getId()
                        );

        if (!assigned) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Faculty is not assigned to this subject and student group"
            );
        }
    }

    // =========================
    // REQUEST VALIDATION
    // =========================

    private void validateMarkRequest(
            StudentMarkCreateRequest request) {

        if (request.getStudentId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student ID is required"
            );
        }

        if (request.getSubjectId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Subject ID is required"
            );
        }

        if (request.getExamId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Exam ID is required"
            );
        }

        if (request.getMarksObtained() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Marks obtained is required"
            );
        }

        if (request.getMarksObtained() < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Marks obtained cannot be negative"
            );
        }
    }

    // =========================
    // STUDENT / SUBJECT / EXAM VALIDATION
    // =========================

    private void validateStudentAndSubject(
            Student student,
            Subject subject,
            Exam exam) {

        StudentGroup examGroup = exam.getStudentGroup();

        if (!student.getStudentGroup().getId()
                .equals(examGroup.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student does not belong to the exam student group"
            );
        }

        if (!subject.getCourse().getId()
                .equals(exam.getCourse().getId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Subject does not belong to the exam course"
            );
        }

        if (!subject.getSemester().getId()
                .equals(exam.getSemester().getId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Subject does not belong to the exam semester"
            );
        }
    }

    // =========================
    // GRADE + RESULT CALCULATION
    // =========================

    private void calculateResult(StudentMark studentMark) {

        double percentage =
                (studentMark.getMarksObtained() * 100.0)
                        / studentMark.getMaxMarks();

        Grade grade;

        if (percentage >= 90) {
            grade = Grade.O;
        } else if (percentage >= 80) {
            grade = Grade.A_PLUS;
        } else if (percentage >= 70) {
            grade = Grade.A;
        } else if (percentage >= 60) {
            grade = Grade.B_PLUS;
        } else if (percentage >= 50) {
            grade = Grade.B;
        } else if (percentage >= 40) {
            grade = Grade.C;
        } else {
            grade = Grade.F;
        }

        ResultStatus resultStatus =
                percentage >= 40
                        ? ResultStatus.PASS
                        : ResultStatus.FAIL;

        studentMark.setGrade(grade);
        studentMark.setResultStatus(resultStatus);
    }

    // =========================
    // RESPONSE CONVERSION
    // =========================

    private StudentMarkResponse convertToResponse(
            StudentMark studentMark) {

        StudentMarkResponse response =
                new StudentMarkResponse();

        response.setId(studentMark.getId());

        response.setStudentId(
                studentMark.getStudent().getId()
        );

        response.setStudentCode(
                studentMark.getStudent().getStudentId()
        );

        response.setStudentName(
                studentMark.getStudent().getName()
        );

        response.setSubjectId(
                studentMark.getSubject().getId()
        );

        response.setSubjectCode(
                studentMark.getSubject().getSubjectCode()
        );

        response.setSubjectName(
                studentMark.getSubject().getSubjectName()
        );

        response.setExamId(
                studentMark.getExam().getId()
        );

        response.setExamName(
                studentMark.getExam().getExamName()
        );

        response.setExamType(
                studentMark.getExam().getExamType().name()
        );

        response.setMarksObtained(
                studentMark.getMarksObtained()
        );

        response.setMaxMarks(
                studentMark.getMaxMarks()
        );

        double percentage =
                (studentMark.getMarksObtained() * 100.0)
                        / studentMark.getMaxMarks();

        response.setPercentage(
                Math.round(percentage * 100.0) / 100.0
        );

        response.setGrade(
                studentMark.getGrade()
        );

        response.setResultStatus(
                studentMark.getResultStatus()
        );

        return response;
    }
}