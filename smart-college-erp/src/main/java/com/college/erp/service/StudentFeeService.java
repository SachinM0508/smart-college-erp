package com.college.erp.service;

import com.college.erp.dto.StudentFeeResponse;
import com.college.erp.entity.*;
import com.college.erp.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class StudentFeeService {

    private final StudentFeeRepository studentFeeRepository;
    private final StudentRepository studentRepository;
    private final FeeStructureRepository feeStructureRepository;
    private final AcademicYearRepository academicYearRepository;
    private final FeeStructureComponentRepository componentRepository;
    private final StudentAccessService studentAccessService;

    public StudentFeeService(
            StudentFeeRepository studentFeeRepository,
            StudentRepository studentRepository,
            FeeStructureRepository feeStructureRepository,
            AcademicYearRepository academicYearRepository,
            FeeStructureComponentRepository componentRepository,
            StudentAccessService studentAccessService) {

        this.studentFeeRepository = studentFeeRepository;
        this.studentRepository = studentRepository;
        this.feeStructureRepository = feeStructureRepository;
        this.academicYearRepository = academicYearRepository;
        this.componentRepository = componentRepository;
        this.studentAccessService = studentAccessService;
    }

    // =========================================================
    // CREATE STUDENT FEE
    // ADMIN ONLY
    // =========================================================

    public StudentFeeResponse createStudentFee(
            Long studentId,
            Long feeStructureId,
            Long academicYearId,
            LocalDate dueDate) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"));

        FeeStructure feeStructure =
                feeStructureRepository.findById(feeStructureId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Fee structure not found"));

        AcademicYear academicYear =
                academicYearRepository.findById(academicYearId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Academic year not found"));

        if (studentFeeRepository.existsByStudentIdAndFeeStructureId(
                studentId,
                feeStructureId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This fee structure is already assigned to the student");
        }

        List<FeeStructureComponent> components =
                componentRepository.findByFeeStructureId(
                        feeStructureId);

        if (components.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Fee structure has no fee components");
        }

        BigDecimal totalAmount = components.stream()
                .map(FeeStructureComponent::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        StudentFee studentFee = new StudentFee();

        studentFee.setStudent(student);
        studentFee.setFeeStructure(feeStructure);
        studentFee.setAcademicYear(academicYear);

        studentFee.setTotalAmount(totalAmount);
        studentFee.setPaidAmount(BigDecimal.ZERO);
        studentFee.setPendingAmount(totalAmount);

        studentFee.setStatus(FeeStatus.PENDING);

        studentFee.setAssignedDate(LocalDate.now());
        studentFee.setDueDate(dueDate);

        StudentFee savedStudentFee =
                studentFeeRepository.save(studentFee);

        return convertToResponse(savedStudentFee);
    }

    // =========================================================
    // GET ALL STUDENT FEES
    // ADMIN ONLY
    // =========================================================

    public List<StudentFeeResponse> getAllStudentFees() {

        return studentFeeRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // =========================================================
    // GET LOGGED-IN STUDENT FEES
    // STUDENT → OWN FEES ONLY
    // =========================================================

    public List<StudentFeeResponse> getByLoggedInStudent(
            Authentication authentication) {

        Student loggedInStudent =
                studentAccessService.getStudentForAuthentication(
                        authentication);

        return studentFeeRepository
                .findByStudentId(loggedInStudent.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // =========================================================
    // GET STUDENT FEE BY ID
    // ADMIN
    // =========================================================

    public StudentFeeResponse getStudentFeeById(Long id) {

        StudentFee studentFee =
                studentFeeRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Student fee not found"));

        return convertToResponse(studentFee);
    }

    // =========================================================
    // GET STUDENT FEE BY ID
    // STUDENT
    // STUDENT → OWN FEE ONLY
    // =========================================================

    public StudentFeeResponse getStudentFeeById(
            Long id,
            Authentication authentication) {

        StudentFee studentFee =
                studentFeeRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Student fee not found"));

        validateStudentOwnership(
                studentFee,
                authentication);

        return convertToResponse(studentFee);
    }

    // =========================================================
    // GET FEES BY STUDENT ID
    // ADMIN
    // =========================================================

    public List<StudentFeeResponse> getByStudent(
            Long studentId) {

        if (!studentRepository.existsById(studentId)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Student not found");
        }

        return studentFeeRepository
                .findByStudentId(studentId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // =========================================================
    // GET FEES BY STUDENT ID
    // STUDENT
    // STUDENT → OWN FEES ONLY
    // =========================================================

    public List<StudentFeeResponse> getByStudent(
            Long studentId,
            Authentication authentication) {

        Student loggedInStudent =
                studentAccessService.getStudentForAuthentication(
                        authentication);

        if (!loggedInStudent.getId().equals(studentId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied");
        }

        return studentFeeRepository
                .findByStudentId(studentId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // =========================================================
    // GET FEES BY ACADEMIC YEAR
    // ADMIN
    // =========================================================

    public List<StudentFeeResponse> getByAcademicYear(
            Long academicYearId) {

        if (!academicYearRepository.existsById(academicYearId)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Academic year not found");
        }

        return studentFeeRepository
                .findByAcademicYearId(academicYearId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // =========================================================
    // GET FEES BY ACADEMIC YEAR
    // STUDENT
    // STUDENT → ONLY THEIR FEES FOR THAT YEAR
    // =========================================================

    public List<StudentFeeResponse> getByAcademicYear(
            Long academicYearId,
            Authentication authentication) {

        Student loggedInStudent =
                studentAccessService.getStudentForAuthentication(
                        authentication);

        if (!academicYearRepository.existsById(academicYearId)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Academic year not found");
        }

        return studentFeeRepository
                .findByAcademicYearId(academicYearId)
                .stream()
                .filter(studentFee ->
                        studentFee.getStudent() != null
                                && studentFee.getStudent()
                                .getId()
                                .equals(loggedInStudent.getId()))
                .map(this::convertToResponse)
                .toList();
    }

    // =========================================================
    // DELETE STUDENT FEE
    // ADMIN ONLY
    // =========================================================

    public void deleteStudentFee(Long id) {

        StudentFee studentFee =
                studentFeeRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Student fee not found"));

        studentFeeRepository.delete(studentFee);
    }

    // =========================================================
    // STUDENT OWNERSHIP VALIDATION
    // =========================================================

    private void validateStudentOwnership(
            StudentFee studentFee,
            Authentication authentication) {

        Student loggedInStudent =
                studentAccessService.getStudentForAuthentication(
                        authentication);

        if (studentFee.getStudent() == null) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Student fee is not linked to a student");
        }

        if (!loggedInStudent.getId()
                .equals(studentFee.getStudent().getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied");
        }
    }

    // =========================================================
    // ENTITY → DTO
    // =========================================================

    private StudentFeeResponse convertToResponse(
            StudentFee studentFee) {

        StudentFeeResponse response =
                new StudentFeeResponse();

        response.setId(studentFee.getId());

        if (studentFee.getStudent() != null) {

            response.setStudentId(
                    studentFee.getStudent().getId());

            response.setStudentName(
                    studentFee.getStudent().getName());
        }

        if (studentFee.getFeeStructure() != null) {

            response.setFeeStructureId(
                    studentFee.getFeeStructure().getId());
        }

        if (studentFee.getAcademicYear() != null) {

            response.setAcademicYearId(
                    studentFee.getAcademicYear().getId());

            response.setAcademicYear(
                    studentFee.getAcademicYear().getYear());
        }

        response.setTotalAmount(
                studentFee.getTotalAmount());

        response.setPaidAmount(
                studentFee.getPaidAmount());

        response.setPendingAmount(
                studentFee.getPendingAmount());

        response.setStatus(
                studentFee.getStatus());

        response.setAssignedDate(
                studentFee.getAssignedDate());

        response.setDueDate(
                studentFee.getDueDate());

        return response;
    }
}
