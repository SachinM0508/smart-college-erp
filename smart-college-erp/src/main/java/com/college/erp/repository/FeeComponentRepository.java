package com.college.erp.repository;

import com.college.erp.entity.FeeComponent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FeeComponentRepository
        extends JpaRepository<FeeComponent, Long> {

    Optional<FeeComponent> findByCode(String code);

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Long id);
}