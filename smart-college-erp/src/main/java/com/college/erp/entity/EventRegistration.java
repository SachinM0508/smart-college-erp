
package com.college.erp.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "event_registrations")
public class EventRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Event being registered for
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private CollegeEvent event;

    // Individual or Team registration
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventRegistrationType registrationType;

    // Team Information
    @Column(length = 100)
    private String teamName;

    // Student who submits the registration
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_leader_id", nullable = false)
    private Student teamLeader;

    // Registration Status
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventRegistrationStatus status =
            EventRegistrationStatus.REGISTERED;

    // Registration Timestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime registeredAt;

    public EventRegistration() {
    }

    @PrePersist
    protected void onCreate() {
        registeredAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CollegeEvent getEvent() {
        return event;
    }

    public void setEvent(CollegeEvent event) {
        this.event = event;
    }

    public EventRegistrationType getRegistrationType() {
        return registrationType;
    }

    public void setRegistrationType(EventRegistrationType registrationType) {
        this.registrationType = registrationType;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public Student getTeamLeader() {
        return teamLeader;
    }

    public void setTeamLeader(Student teamLeader) {
        this.teamLeader = teamLeader;
    }

    public EventRegistrationStatus getStatus() {
        return status;
    }

    public void setStatus(EventRegistrationStatus status) {
        this.status = status;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }
}
