
package com.college.erp.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public class EventRegistrationRequest {

    private String teamName;

    @NotEmpty(message = "At least one student must be selected")
    @Size(max = 100, message = "Maximum 100 team members allowed")
    private List<Long> studentIds;

    // Getters and Setters

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public List<Long> getStudentIds() {
        return studentIds;
    }

    public void setStudentIds(List<Long> studentIds) {
        this.studentIds = studentIds;
    }
}
