package com.college.erp.service;

import com.college.erp.dto.SubjectRegistrationCreateRequest;
import com.college.erp.dto.SubjectRegistrationResponse;
import com.college.erp.entity.*;
import com.college.erp.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class SubjectRegistrationService {

    private final SubjectRegistrationRepository registrationRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final StudentGroupRepository studentGroupRepository;
    private final AcademicYearRepository academicYearRepository;

    public SubjectRegistrationService(
            SubjectRegistrationRepository registrationRepository,
            StudentRepository studentRepository,
            SubjectRepository subjectRepository,
            StudentGroupRepository studentGroupRepository,
            AcademicYearRepository academicYearRepository) {

        this.registrationRepository = registrationRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.studentGroupRepository = studentGroupRepository;
        this.academicYearRepository = academicYearRepository;
    }

    @Transactional
    public SubjectRegistrationResponse createRegistration(
            SubjectRegistrationCreateRequest request) {

        validateRequest(request);

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"));

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Subject not found"));

        StudentGroup studentGroup = studentGroupRepository.findById(
                request.getStudentGroupId()
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Student group not found"));

        AcademicYear academicYear = academicYearRepository.findById(
                request.getAcademicYearId()
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Academic year not found"));

        validateAcademicStructure(
                student,
                subject,
                studentGroup,
                academicYear
        );

        boolean duplicate =
                registrationRepository
                        .existsByStudentIdAndSubjectIdAndAcademicYearId(
                                student.getId(),
                                subject.getId(),
                                academicYear.getId()
                        );

        if (duplicate) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Student is already registered for this subject in this academic year"
            );
        }

        SubjectRegistration registration =
                new SubjectRegistration();

        registration.setStudent(student);
        registration.setSubject(subject);
        registration.setStudentGroup(studentGroup);
        registration.setAcademicYear(academicYear);
        registration.setRegistrationDate(LocalDate.now());
        registration.setStatus(RegistrationStatus.REGISTERED);

        return convertToResponse(
                registrationRepository.save(registration)
        );
    }

    public List<SubjectRegistrationResponse> getAllRegistrations() {

        return registrationRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public SubjectRegistrationResponse getRegistrationById(Long id) {

        SubjectRegistration registration =
                registrationRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Subject registration not found"));

        return convertToResponse(registration);
    }

    public List<SubjectRegistrationResponse> getByStudent(
            Long studentId) {

        return registrationRepository.findByStudentId(studentId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public List<SubjectRegistrationResponse> getBySubject(
            Long subjectId) {

        return registrationRepository.findBySubjectId(subjectId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public List<SubjectRegistrationResponse> getByStudentGroup(
            Long studentGroupId) {

        return registrationRepository
                .findByStudentGroupId(studentGroupId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public List<SubjectRegistrationResponse> getByAcademicYear(
            Long academicYearId) {

        return registrationRepository
                .findByAcademicYearId(academicYearId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public List<SubjectRegistrationResponse> getByStudentAndAcademicYear(
            Long studentId,
            Long academicYearId) {

        return registrationRepository
                .findByStudentIdAndAcademicYearId(
                        studentId,
                        academicYearId
                )
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional
    public SubjectRegistrationResponse updateRegistration(
            Long id,
            SubjectRegistrationCreateRequest request) {

        validateRequest(request);

        SubjectRegistration registration =
                registrationRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Subject registration not found"));

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"));

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Subject not found"));

        StudentGroup studentGroup = studentGroupRepository.findById(
                request.getStudentGroupId()
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Student group not found"));

        AcademicYear academicYear = academicYearRepository.findById(
                request.getAcademicYearId()
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Academic year not found"));

        validateAcademicStructure(
                student,
                subject,
                studentGroup,
                academicYear
        );

        boolean duplicate =
                registrationRepository
                        .existsByStudentIdAndSubjectIdAndAcademicYearIdAndIdNot(
                                student.getId(),
                                subject.getId(),
                                academicYear.getId(),
                                id
                        );

        if (duplicate) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Student is already registered for this subject in this academic year"
            );
        }

        registration.setStudent(student);
        registration.setSubject(subject);
        registration.setStudentGroup(studentGroup);
        registration.setAcademicYear(academicYear);

        return convertToResponse(
                registrationRepository.save(registration)
        );
    }

    @Transactional
    public void deleteRegistration(Long id) {

        SubjectRegistration registration =
                registrationRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Subject registration not found"));

        registrationRepository.delete(registration);
    }

    private void validateRequest(
            SubjectRegistrationCreateRequest request) {

        if (request.getStudentId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student is required");
        }

        if (request.getSubjectId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Subject is required");
        }

        if (request.getStudentGroupId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student group is required");
        }

        if (request.getAcademicYearId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Academic year is required");
        }
    }

    private void validateAcademicStructure(
            Student student,
            Subject subject,
            StudentGroup studentGroup,
            AcademicYear academicYear) {

        /*
         * Student must belong to the selected group.
         */
        if (student.getStudentGroup() == null ||
                !student.getStudentGroup().getId()
                        .equals(studentGroup.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student does not belong to the selected student group"
            );
        }

        /*
         * Subject must belong to the group's course.
         */
        if (!subject.getCourse().getId()
                .equals(studentGroup.getCourse().getId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Subject does not belong to the student group's course"
            );
        }

        /*
         * Subject must belong to the group's semester.
         */
        if (!subject.getSemester().getId()
                .equals(studentGroup.getSemester().getId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Subject does not belong to the student group's semester"
            );
        }

        /*
         * Group must belong to the selected academic year.
         */
        if (!studentGroup.getAcademicYear().getId()
                .equals(academicYear.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student group does not belong to the selected academic year"
            );
        }
    }

    private SubjectRegistrationResponse convertToResponse(
            SubjectRegistration registration) {

        SubjectRegistrationResponse response =
                new SubjectRegistrationResponse();

        response.setId(registration.getId());

        response.setStudentId(
                registration.getStudent().getId());

        response.setStudentCode(
                registration.getStudent().getStudentId());

        response.setStudentName(
                registration.getStudent().getName());

        response.setSubjectId(
                registration.getSubject().getId());

        response.setSubjectCode(
                registration.getSubject().getSubjectCode());

        response.setSubjectName(
                registration.getSubject().getSubjectName());

        response.setStudentGroupId(
                registration.getStudentGroup().getId());

        response.setStudentGroupName(
                registration.getStudentGroup().getGroupName());

        response.setSectionName(
                registration.getStudentGroup()
                        .getSection()
                        .getName());

        response.setAcademicYearId(
                registration.getAcademicYear().getId());

        response.setAcademicYear(
                registration.getAcademicYear().getYear());

        response.setRegistrationDate(
                registration.getRegistrationDate());

        response.setStatus(
                registration.getStatus());

        return response;
    }
}