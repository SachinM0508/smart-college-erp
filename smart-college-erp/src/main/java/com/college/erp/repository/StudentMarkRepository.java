package com.college.erp.repository;

import com.college.erp.entity.StudentMark;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentMarkRepository
        extends JpaRepository<StudentMark, Long> {

    List<StudentMark> findByStudentId(Long studentId);

    List<StudentMark> findBySubjectId(Long subjectId);

    List<StudentMark> findByExamId(Long examId);

    List<StudentMark> findByStudentIdAndExamId(
            Long studentId,
            Long examId
    );

    List<StudentMark> findByStudentIdAndSubjectId(
            Long studentId,
            Long subjectId
    );

    boolean existsByStudentIdAndSubjectIdAndExamId(
            Long studentId,
            Long subjectId,
            Long examId
    );

    boolean existsByStudentIdAndSubjectIdAndExamIdAndIdNot(
            Long studentId,
            Long subjectId,
            Long examId,
            Long id
    );
}