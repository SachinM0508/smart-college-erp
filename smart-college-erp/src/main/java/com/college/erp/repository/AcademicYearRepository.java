package com.college.erp.repository;

import com.college.erp.entity.AcademicYear;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AcademicYearRepository
        extends JpaRepository<AcademicYear, Long> {

    List<AcademicYear> findByActiveTrue();

}