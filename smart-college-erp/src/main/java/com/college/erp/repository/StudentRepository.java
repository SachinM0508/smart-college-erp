package com.college.erp.repository;

import com.college.erp.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByUserId(Long userId);

    Optional<Student> findByStudentId(String studentId);

    List<Student> findByStudentGroupId(Long studentGroupId);

    boolean existsByStudentId(String studentId);

    boolean existsByApaarId(String apaarId);

    boolean existsByAadhar(String aadhar);
}