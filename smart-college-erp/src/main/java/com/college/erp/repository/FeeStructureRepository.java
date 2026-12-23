package com.college.erp.repository;

import com.college.erp.entity.AdmissionType;
import com.college.erp.entity.FeeStructure;
import com.college.erp.entity.FundingCategory;
import com.college.erp.entity.InstitutionType;
import com.college.erp.entity.SeatType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FeeStructureRepository
        extends JpaRepository<FeeStructure, Long> {

    List<FeeStructure> findByCourseId(Long courseId);

    List<FeeStructure> findByAcademicYearId(Long academicYearId);

    List<FeeStructure> findByAdmissionType(AdmissionType admissionType);

    List<FeeStructure> findBySeatType(SeatType seatType);

    List<FeeStructure> findByFundingCategory(FundingCategory fundingCategory);

    Optional<FeeStructure> findByCourseIdAndAcademicYearIdAndAdmissionTypeAndSeatTypeAndInstitutionTypeAndFundingCategory(
            Long courseId,
            Long academicYearId,
            AdmissionType admissionType,
            SeatType seatType,
            InstitutionType institutionType,
            FundingCategory fundingCategory
    );

    boolean existsByCourseIdAndAcademicYearIdAndAdmissionTypeAndSeatTypeAndInstitutionTypeAndFundingCategory(
            Long courseId,
            Long academicYearId,
            AdmissionType admissionType,
            SeatType seatType,
            InstitutionType institutionType,
            FundingCategory fundingCategory
    );

    boolean existsByCourseIdAndAcademicYearIdAndAdmissionTypeAndSeatTypeAndInstitutionTypeAndFundingCategoryAndIdNot(
            Long courseId,
            Long academicYearId,
            AdmissionType admissionType,
            SeatType seatType,
            InstitutionType institutionType,
            FundingCategory fundingCategory,
            Long id
    );
}