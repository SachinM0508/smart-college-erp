
package com.college.erp.repository;

import com.college.erp.entity.EventRegistration;
import com.college.erp.entity.EventRegistrationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRegistrationRepository
        extends JpaRepository<EventRegistration, Long> {

    // Get all registrations for an event
    List<EventRegistration> findByEventId(Long eventId);

    // Get registrations by event and status
    List<EventRegistration> findByEventIdAndStatus(
            Long eventId,
            EventRegistrationStatus status
    );

    // Get registrations submitted by a particular student
    List<EventRegistration> findByTeamLeaderId(Long studentId);

    // Get active registrations submitted by a student
    List<EventRegistration> findByTeamLeaderIdAndStatus(
            Long studentId,
            EventRegistrationStatus status
    );

    // Check duplicate registration by team leader
    boolean existsByEventIdAndTeamLeaderIdAndStatus(
            Long eventId,
            Long studentId,
            EventRegistrationStatus status
    );
}
