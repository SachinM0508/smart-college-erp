
package com.college.erp.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "event_departments",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"event_id", "department_id"}
                )
        }
)
public class EventDepartment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private CollegeEvent event;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    public EventDepartment() {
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

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }
}
