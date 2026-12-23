package com.college.erp.repository;

import com.college.erp.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    boolean existsByEmployeeId(String employeeId);

    boolean existsByAadhar(String aadhar);

    boolean existsByPanNumber(String panNumber);

    boolean existsByEmployeeIdAndIdNot(String employeeId, Long id);

    boolean existsByAadharAndIdNot(String aadhar, Long id);

    boolean existsByPanNumberAndIdNot(String panNumber, Long id);

    Optional<Employee> findByUserId(Long userId);
}