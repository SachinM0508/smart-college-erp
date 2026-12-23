package com.college.erp.service;

import com.college.erp.dto.AdmissionCreateRequest;
import com.college.erp.dto.AdmissionResponse;
import com.college.erp.entity.Admission;
import com.college.erp.entity.AcademicYear;
import com.college.erp.entity.Course;
import com.college.erp.entity.Student;
import com.college.erp.repository.AcademicYearRepository;
import com.college.erp.repository.AdmissionRepository;
import com.college.erp.repository.CourseRepository;
import com.college.erp.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class AdmissionService {

    private final AdmissionRepository admissionRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final AcademicYearRepository academicYearRepository;

    public AdmissionService(
            AdmissionRepository admissionRepository,
            StudentRepository studentRepository,
            CourseRepository courseRepository,
            AcademicYearRepository academicYearRepository) {

        this.admissionRepository = admissionRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.academicYearRepository = academicYearRepository;
    }

    // =========================================================
    // CREATE ADMISSION
    // =========================================================
    public AdmissionResponse createAdmission(
            AdmissionCreateRequest request) {

        // Check student
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        // One student should have only one admission
        if (admissionRepository.existsByStudentId(student.getId())) {
            throw new RuntimeException(
                    "Admission already exists for this student");
        }

        // Funding category is required
        if (request.getFundingCategory() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Funding category is required"
            );
        }

        // Find course
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() ->
                        new RuntimeException("Course not found"));

        // Find academic year
        AcademicYear academicYear =
                academicYearRepository.findById(request.getAcademicYearId())
                        .orElseThrow(() ->
                                new RuntimeException("Academic year not found"));

        // Create admission
        Admission admission = new Admission();

        admission.setStudent(student);
        admission.setCourse(course);
        admission.setAcademicYear(academicYear);
        admission.setAdmissionType(request.getAdmissionType());
        admission.setSeatType(request.getSeatType());
        admission.setInstitutionType(request.getInstitutionType());
        admission.setFundingCategory(request.getFundingCategory());
        admission.setAdmissionDate(request.getAdmissionDate());

        Admission savedAdmission =
                admissionRepository.save(admission);

        return convertToResponse(savedAdmission);
    }

    // =========================================================
    // GET ALL ADMISSIONS
    // =========================================================
    public List<Admission> getAllAdmissions() {
        return admissionRepository.findAll();
    }

    // =========================================================
    // GET ADMISSION BY ID
    // =========================================================
    public Optional<Admission> getAdmissionById(Long id) {
        return admissionRepository.findById(id);
    }

    // =========================================================
    // GET ADMISSION BY STUDENT
    // =========================================================
    public Optional<Admission> getAdmissionByStudentId(Long studentId) {
        return admissionRepository.findByStudentId(studentId);
    }

    // =========================================================
    // UPDATE ADMISSION
    // =========================================================
    public AdmissionResponse updateAdmission(
            Long id,
            AdmissionCreateRequest request) {

        Admission admission = admissionRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Admission not found"));

        // Funding category is required
        if (request.getFundingCategory() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Funding category is required"
            );
        }

        // Find student
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        // Find course
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() ->
                        new RuntimeException("Course not found"));

        // Find academic year
        AcademicYear academicYear =
                academicYearRepository.findById(request.getAcademicYearId())
                        .orElseThrow(() ->
                                new RuntimeException("Academic year not found"));

        // If student is being changed, make sure another admission
        // doesn't already belong to that student.
        if (!admission.getStudent().getId().equals(student.getId())
                && admissionRepository.existsByStudentId(student.getId())) {

            throw new RuntimeException(
                    "Admission already exists for this student");
        }

        // Update admission
        admission.setStudent(student);
        admission.setCourse(course);
        admission.setAcademicYear(academicYear);
        admission.setAdmissionType(request.getAdmissionType());
        admission.setSeatType(request.getSeatType());
        admission.setInstitutionType(request.getInstitutionType());
        admission.setFundingCategory(request.getFundingCategory());
        admission.setAdmissionDate(request.getAdmissionDate());

        Admission updatedAdmission =
                admissionRepository.save(admission);

        return convertToResponse(updatedAdmission);
    }

    // =========================================================
    // DELETE ADMISSION
    // =========================================================
    public void deleteAdmission(Long id) {

        Admission admission = admissionRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Admission not found"));

        admissionRepository.delete(admission);
    }

    // =========================================================
    // CONVERT ENTITY → RESPONSE
    // =========================================================
    public AdmissionResponse convertToResponse(Admission admission) {

        AdmissionResponse response = new AdmissionResponse();

        response.setId(admission.getId());

        // Student details
        if (admission.getStudent() != null) {
            response.setStudentId(admission.getStudent().getId());
            response.setStudentName(admission.getStudent().getName());
        }

        // Course details
        if (admission.getCourse() != null) {
            response.setCourseId(admission.getCourse().getId());
            response.setCourseName(
                    admission.getCourse().getCourseName());
        }

        // Academic year details
        if (admission.getAcademicYear() != null) {
            response.setAcademicYearId(
                    admission.getAcademicYear().getId());

            response.setAcademicYear(
                    admission.getAcademicYear().getYear());
        }

        // Admission details
        response.setAdmissionType(
                admission.getAdmissionType());

        response.setSeatType(
                admission.getSeatType());

        response.setInstitutionType(
                admission.getInstitutionType());

        response.setFundingCategory(
                admission.getFundingCategory());

        response.setAdmissionDate(
                admission.getAdmissionDate());

        return response;
    }
}