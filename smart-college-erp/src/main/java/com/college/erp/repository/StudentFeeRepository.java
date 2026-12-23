package com.college.erp.repository;

import com.college.erp.entity.StudentFee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;

public interface StudentFeeRepository extends JpaRepository<StudentFee, Long> {

    List<StudentFee> findByStudentId(Long studentId);

    List<StudentFee> findByAcademicYearId(Long academicYearId);

    Optional<StudentFee> findByStudentIdAndFeeStructureId(
            Long studentId,
            Long feeStructureId
    );

    boolean existsByStudentIdAndFeeStructureId(
            Long studentId,
            Long feeStructureId
    );

    @Query("""
        SELECT COALESCE(SUM(s.totalAmount), 0)
        FROM StudentFee s
        WHERE s.academicYear.id = :yearId
        """)
    BigDecimal sumTotalFees(@Param("yearId") Long yearId);


    @Query("""
        SELECT COALESCE(SUM(s.paidAmount), 0)
        FROM StudentFee s
        WHERE s.academicYear.id = :yearId
        """)
    BigDecimal sumCollectedFees(@Param("yearId") Long yearId);


    @Query("""
        SELECT COALESCE(SUM(s.pendingAmount), 0)
        FROM StudentFee s
        WHERE s.academicYear.id = :yearId
        """)
    BigDecimal sumPendingFees(@Param("yearId") Long yearId);
}
