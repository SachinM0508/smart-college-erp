package com.college.erp.repository;

import com.college.erp.entity.FeeStructureComponent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeeStructureComponentRepository
        extends JpaRepository<FeeStructureComponent, Long> {

    List<FeeStructureComponent> findByFeeStructureId(Long feeStructureId);

    boolean existsByFeeStructureIdAndFeeComponentId(
            Long feeStructureId,
            Long feeComponentId
    );

    boolean existsByFeeStructureIdAndFeeComponentIdAndIdNot(
            Long feeStructureId,
            Long feeComponentId,
            Long id
    );
}