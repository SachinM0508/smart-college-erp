
package com.college.erp.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "event_student_groups",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"event_id", "student_group_id"}
                )
        }
)
public class EventStudentGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private CollegeEvent event;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_group_id", nullable = false)
    private StudentGroup studentGroup;

    public EventStudentGroup() {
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

    public StudentGroup getStudentGroup() {
        return studentGroup;
    }

    public void setStudentGroup(StudentGroup studentGroup) {
        this.studentGroup = studentGroup;
    }
}
