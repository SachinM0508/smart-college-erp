package com.college.erp.repository;

import com.college.erp.entity.SubjectRegistration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubjectRegistrationRepository
        extends JpaRepository<SubjectRegistration, Long> {

    List<SubjectRegistration> findByStudentId(Long studentId);

    List<SubjectRegistration> findBySubjectId(Long subjectId);

    List<SubjectRegistration> findByStudentGroupId(Long studentGroupId);

    List<SubjectRegistration> findByAcademicYearId(Long academicYearId);

    List<SubjectRegistration> findByStudentIdAndAcademicYearId(
            Long studentId,
            Long academicYearId
    );

    boolean existsByStudentIdAndSubjectIdAndAcademicYearId(
            Long studentId,
            Long subjectId,
            Long academicYearId
    );

    boolean existsByStudentIdAndSubjectIdAndAcademicYearIdAndIdNot(
            Long studentId,
            Long subjectId,
            Long academicYearId,
            Long id
    );
}