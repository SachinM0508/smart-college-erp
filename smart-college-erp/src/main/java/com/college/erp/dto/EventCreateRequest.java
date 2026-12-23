
package com.college.erp.dto;

import com.college.erp.entity.EventCategory;
import com.college.erp.entity.EventRegistrationType;
import com.college.erp.entity.EventVisibility;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;
import java.util.List;

public class EventCreateRequest {

    @NotBlank(message = "Event name is required")
    @Size(max = 150, message = "Event name cannot exceed 150 characters")
    private String eventName;

    private String description;

    @NotNull(message = "Event category is required")
    private EventCategory category;

    private String venue;

    @NotNull(message = "Event start date and time are required")
    private LocalDateTime startDateTime;

    @NotNull(message = "Event end date and time are required")
    private LocalDateTime endDateTime;

    @NotNull(message = "Registration start date is required")
    private LocalDateTime registrationStart;

    @NotNull(message = "Registration end date is required")
    private LocalDateTime registrationEnd;

    @NotNull(message = "Event visibility is required")
    private EventVisibility visibility;

    @NotNull(message = "Registration type is required")
    private EventRegistrationType registrationType;

    @Min(value = 1, message = "Maximum participants must be at least 1")
    private Integer maxParticipants;

    private Integer minTeamSize;
    private Integer maxTeamSize;

    @NotNull(message = "Coordinator user ID is required")
    private Long coordinatorUserId;

    private List<Long> departmentIds;
    private List<Long> studentGroupIds;

    // Getters and Setters

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public EventCategory getCategory() {
        return category;
    }

    public void setCategory(EventCategory category) {
        this.category = category;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public void setStartDateTime(LocalDateTime startDateTime) {
        this.startDateTime = startDateTime;
    }

    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }

    public void setEndDateTime(LocalDateTime endDateTime) {
        this.endDateTime = endDateTime;
    }

    public LocalDateTime getRegistrationStart() {
        return registrationStart;
    }

    public void setRegistrationStart(LocalDateTime registrationStart) {
        this.registrationStart = registrationStart;
    }

    public LocalDateTime getRegistrationEnd() {
        return registrationEnd;
    }

    public void setRegistrationEnd(LocalDateTime registrationEnd) {
        this.registrationEnd = registrationEnd;
    }

    public EventVisibility getVisibility() {
        return visibility;
    }

    public void setVisibility(EventVisibility visibility) {
        this.visibility = visibility;
    }

    public EventRegistrationType getRegistrationType() {
        return registrationType;
    }

    public void setRegistrationType(EventRegistrationType registrationType) {
        this.registrationType = registrationType;
    }

    public Integer getMaxParticipants() {
        return maxParticipants;
    }

    public void setMaxParticipants(Integer maxParticipants) {
        this.maxParticipants = maxParticipants;
    }

    public Integer getMinTeamSize() {
        return minTeamSize;
    }

    public void setMinTeamSize(Integer minTeamSize) {
        this.minTeamSize = minTeamSize;
    }

    public Integer getMaxTeamSize() {
        return maxTeamSize;
    }

    public void setMaxTeamSize(Integer maxTeamSize) {
        this.maxTeamSize = maxTeamSize;
    }

    public Long getCoordinatorUserId() {
        return coordinatorUserId;
    }

    public void setCoordinatorUserId(Long coordinatorUserId) {
        this.coordinatorUserId = coordinatorUserId;
    }

    public List<Long> getDepartmentIds() {
        return departmentIds;
    }

    public void setDepartmentIds(List<Long> departmentIds) {
        this.departmentIds = departmentIds;
    }

    public List<Long> getStudentGroupIds() {
        return studentGroupIds;
    }

    public void setStudentGroupIds(List<Long> studentGroupIds) {
        this.studentGroupIds = studentGroupIds;
    }
}
