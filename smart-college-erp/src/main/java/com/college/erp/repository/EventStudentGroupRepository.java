
package com.college.erp.repository;

import com.college.erp.entity.EventStudentGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventStudentGroupRepository
        extends JpaRepository<EventStudentGroup, Long> {

    // Get all student groups assigned to an event
    List<EventStudentGroup> findByEventId(Long eventId);

    // Check whether a group is already assigned
    boolean existsByEventIdAndStudentGroupId(
            Long eventId,
            Long studentGroupId
    );

    // Find events assigned to a particular student group
    List<EventStudentGroup> findByStudentGroupId(Long studentGroupId);

    // Remove all group mappings for an event
    void deleteByEventId(Long eventId);
}
