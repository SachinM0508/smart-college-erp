package com.college.erp.repository;

import com.college.erp.entity.Payroll;
import com.college.erp.entity.PayrollStatus;
import com.college.erp.entity.PayrollType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PayrollRepository extends JpaRepository<Payroll, Long> {

    boolean existsByPersonTypeAndPersonIdAndPayrollMonthAndPayrollYear(
            PayrollType personType,
            Long personId,
            Integer payrollMonth,
            Integer payrollYear
    );

    List<Payroll> findByPersonTypeAndPersonId(
            PayrollType personType,
            Long personId
    );

    List<Payroll> findByPayrollMonthAndPayrollYear(
            Integer payrollMonth,
            Integer payrollYear
    );

    List<Payroll> findByStatus(PayrollStatus status);
}