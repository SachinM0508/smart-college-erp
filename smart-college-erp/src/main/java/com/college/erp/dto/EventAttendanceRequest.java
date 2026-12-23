
package com.college.erp.dto;

import com.college.erp.entity.EventAttendanceStatus;
import jakarta.validation.constraints.NotNull;

public class EventAttendanceRequest {

    @NotNull(message = "Attendance status is required")
    private EventAttendanceStatus attendanceStatus;

    public EventAttendanceStatus getAttendanceStatus() {
        return attendanceStatus;
    }

    public void setAttendanceStatus(EventAttendanceStatus attendanceStatus) {
        this.attendanceStatus = attendanceStatus;
    }
}
