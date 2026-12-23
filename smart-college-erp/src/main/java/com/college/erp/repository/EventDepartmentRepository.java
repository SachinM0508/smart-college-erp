
package com.college.erp.repository;

import com.college.erp.entity.EventDepartment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventDepartmentRepository
        extends JpaRepository<EventDepartment, Long> {

    // Get all departments assigned to an event
    List<EventDepartment> findByEventId(Long eventId);

    // Check whether a department is already assigned
    boolean existsByEventIdAndDepartmentId(
            Long eventId,
            Long departmentId
    );

    // Remove all department mappings for an event
    void deleteByEventId(Long eventId);
}
