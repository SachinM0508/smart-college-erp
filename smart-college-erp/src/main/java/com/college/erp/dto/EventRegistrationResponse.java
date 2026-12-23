
package com.college.erp.dto;

import com.college.erp.entity.EventAttendanceStatus;
import com.college.erp.entity.EventRegistrationStatus;
import com.college.erp.entity.EventRegistrationType;

import java.time.LocalDateTime;
import java.util.List;

public class EventRegistrationResponse {

    private Long registrationId;
    private Long eventId;
    private String eventName;

    private EventRegistrationType registrationType;
    private String teamName;

    private Long teamLeaderId;
    private String teamLeaderName;

    private EventRegistrationStatus status;
    private LocalDateTime registeredAt;

    private List<RegistrationMemberResponse> members;

    // Getters and Setters

    public Long getRegistrationId() {
        return registrationId;
    }

    public void setRegistrationId(Long registrationId) {
        this.registrationId = registrationId;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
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

    public Long getTeamLeaderId() {
        return teamLeaderId;
    }

    public void setTeamLeaderId(Long teamLeaderId) {
        this.teamLeaderId = teamLeaderId;
    }

    public String getTeamLeaderName() {
        return teamLeaderName;
    }

    public void setTeamLeaderName(String teamLeaderName) {
        this.teamLeaderName = teamLeaderName;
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

    public void setRegisteredAt(LocalDateTime registeredAt) {
        this.registeredAt = registeredAt;
    }

    public List<RegistrationMemberResponse> getMembers() {
        return members;
    }

    public void setMembers(List<RegistrationMemberResponse> members) {
        this.members = members;
    }

    // Nested member response DTO

    public static class RegistrationMemberResponse {

        private Long studentId;
        private String studentCode;
        private String studentName;
        private EventAttendanceStatus attendanceStatus;

        public Long getStudentId() {
            return studentId;
        }

        public void setStudentId(Long studentId) {
            this.studentId = studentId;
        }

        public String getStudentCode() {
            return studentCode;
        }

        public void setStudentCode(String studentCode) {
            this.studentCode = studentCode;
        }

        public String getStudentName() {
            return studentName;
        }

        public void setStudentName(String studentName) {
            this.studentName = studentName;
        }

        public EventAttendanceStatus getAttendanceStatus() {
            return attendanceStatus;
        }

        public void setAttendanceStatus(EventAttendanceStatus attendanceStatus) {
            this.attendanceStatus = attendanceStatus;
        }
    }
}
