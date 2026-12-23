
package com.college.erp.repository;
import com.college.erp.entity.EventVisibility;
import com.college.erp.entity.CollegeEvent;
import com.college.erp.entity.EventStatus;
import com.college.erp.entity.EventCategory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CollegeEventRepository
        extends JpaRepository<CollegeEvent, Long> {

    // Find events by status
    List<CollegeEvent> findByStatus(EventStatus status);

    // Find events by category
    List<CollegeEvent> findByCategory(EventCategory category);

    // Find events created by an admin
    List<CollegeEvent> findByCreatedById(Long userId);

    // Find events assigned to a coordinator
    List<CollegeEvent> findByCoordinatorId(Long userId);

    // Find events by status and category
    List<CollegeEvent> findByStatusAndCategory(
            EventStatus status,
            EventCategory category
    );

    // Find published events visible to a specific student

    @Query("""
    SELECT DISTINCT e
    FROM CollegeEvent e
    WHERE e.status = :status
    AND (
        e.visibility = :collegeWide
        OR (
            e.visibility = :targeted
            AND (
                EXISTS (
                    SELECT ed
                    FROM EventDepartment ed
                    WHERE ed.event.id = e.id
                    AND ed.department.id = :departmentId
                )
                OR EXISTS (
                    SELECT esg
                    FROM EventStudentGroup esg
                    WHERE esg.event.id = e.id
                    AND esg.studentGroup.id = :studentGroupId
                )
            )
        )
    )
    ORDER BY e.startDateTime ASC
    """)
    List<CollegeEvent> findVisibleEventsForStudent(
            @Param("status") EventStatus status,
            @Param("collegeWide") EventVisibility collegeWide,
            @Param("targeted") EventVisibility targeted,
            @Param("departmentId") Long departmentId,
            @Param("studentGroupId") Long studentGroupId
    );

    long countByStatusAndStartDateTimeAfter(
            EventStatus status,
            LocalDateTime startDateTime
    );
}
