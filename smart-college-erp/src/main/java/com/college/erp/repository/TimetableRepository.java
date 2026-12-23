package com.college.erp.repository;

import com.college.erp.entity.Timetable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TimetableRepository extends JpaRepository<Timetable, Long> {

    List<Timetable> findByStudentGroupId(Long studentGroupId);

    List<Timetable> findByFacultyId(Long facultyId);

    List<Timetable> findBySubjectId(Long subjectId);

    List<Timetable> findByAcademicYearId(Long academicYearId);

    List<Timetable> findByDayOfWeek(String dayOfWeek);

    boolean existsByStudentGroupIdAndAcademicYearIdAndDayOfWeekAndPeriodNumber(
            Long studentGroupId,
            Long academicYearId,
            String dayOfWeek,
            Integer periodNumber
    );

    boolean existsByStudentGroupIdAndAcademicYearIdAndDayOfWeekAndPeriodNumberAndIdNot(
            Long studentGroupId,
            Long academicYearId,
            String dayOfWeek,
            Integer periodNumber,
            Long id
    );
}