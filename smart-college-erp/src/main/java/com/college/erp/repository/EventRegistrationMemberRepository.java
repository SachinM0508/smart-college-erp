
package com.college.erp.repository;

import com.college.erp.entity.EventRegistrationMember;
import com.college.erp.entity.EventRegistrationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRegistrationMemberRepository
        extends JpaRepository<EventRegistrationMember, Long> {

    // Get all members of a registration
    List<EventRegistrationMember> findByRegistrationId(Long registrationId);

    // Get all event registrations of a student
    List<EventRegistrationMember> findByStudentId(Long studentId);

    // Check whether a student is already participating
    @Query("""
        SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END
        FROM EventRegistrationMember m
        WHERE m.registration.event.id = :eventId
        AND m.student.id = :studentId
        AND m.registration.status = :status
        """)
    boolean existsActiveParticipation(
            @Param("eventId") Long eventId,
            @Param("studentId") Long studentId,
            @Param("status") EventRegistrationStatus status
    );

    // Count actual participants in an event
    @Query("""
        SELECT COUNT(m)
        FROM EventRegistrationMember m
        WHERE m.registration.event.id = :eventId
        AND m.registration.status = :status
        """)
    long countParticipantsByEvent(
            @Param("eventId") Long eventId,
            @Param("status") EventRegistrationStatus status
    );

    // Get members belonging to active registrations
    List<EventRegistrationMember>
    findByRegistrationEventIdAndRegistrationStatus(
            Long eventId,
            EventRegistrationStatus status
    );
}
