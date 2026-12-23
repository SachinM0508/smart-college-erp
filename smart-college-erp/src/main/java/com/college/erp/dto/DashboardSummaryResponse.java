package com.college.erp.dto;

import java.math.BigDecimal;

public record DashboardSummaryResponse(

        long totalStudents,
        long totalFaculty,
        long totalEmployees,
        long totalDepartments,

        long presentToday,
        long absentToday,
        Double attendanceToday,

        BigDecimal totalFees,
        BigDecimal collectedFees,
        BigDecimal pendingFees,

        long upcomingEvents,

        Long academicYearId,
        String academicYear

) {
}