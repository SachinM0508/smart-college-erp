
package com.college.erp.service;

import com.college.erp.dto.DashboardSummaryResponse;
import com.college.erp.entity.AcademicYear;
import com.college.erp.entity.AttendanceStatus;
import com.college.erp.entity.EventStatus;
import com.college.erp.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final AttendanceRepository attendanceRepository;
    private final StudentFeeRepository studentFeeRepository;
    private final CollegeEventRepository collegeEventRepository;
    private final AcademicYearRepository academicYearRepository;

    public DashboardService(
            StudentRepository studentRepository,
            FacultyRepository facultyRepository,
            EmployeeRepository employeeRepository,
            DepartmentRepository departmentRepository,
            AttendanceRepository attendanceRepository,
            StudentFeeRepository studentFeeRepository,
            CollegeEventRepository collegeEventRepository,
            AcademicYearRepository academicYearRepository
    ) {

        this.studentRepository = studentRepository;
        this.facultyRepository = facultyRepository;
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.attendanceRepository = attendanceRepository;
        this.studentFeeRepository = studentFeeRepository;
        this.collegeEventRepository = collegeEventRepository;
        this.academicYearRepository = academicYearRepository;
    }

    public DashboardSummaryResponse getDashboardSummary() {

        ZoneId zone = ZoneId.of("Asia/Kolkata");

        LocalDateTime now = LocalDateTime.now(zone);
        LocalDate today = now.toLocalDate();

        // Basic Statistics

        long totalStudents = studentRepository.count();

        long totalFaculty = facultyRepository.count();

        long totalEmployees = employeeRepository.count();

        long totalDepartments = departmentRepository.count();

        // Active Academic Year

        List<AcademicYear> activeYears =
                academicYearRepository.findByActiveTrue();

        AcademicYear activeYear =
                activeYears.size() == 1
                        ? activeYears.get(0)
                        : null;

        Long academicYearId = null;
        String academicYear = null;

        // Attendance Statistics

        long presentToday = 0;
        long absentToday = 0;

        Double attendanceToday = null;

        // Fee Statistics

        BigDecimal totalFees = null;
        BigDecimal collectedFees = null;
        BigDecimal pendingFees = null;

        if (activeYear != null) {

            academicYearId = activeYear.getId();

            academicYear = activeYear.getYear();

            presentToday =
                    attendanceRepository
                            .countByAttendanceDateAndAcademicYearIdAndStatus(
                                    today,
                                    academicYearId,
                                    AttendanceStatus.PRESENT
                            );

            absentToday =
                    attendanceRepository
                            .countByAttendanceDateAndAcademicYearIdAndStatus(
                                    today,
                                    academicYearId,
                                    AttendanceStatus.ABSENT
                            );

            long totalAttendance =
                    presentToday + absentToday;

            if (totalAttendance > 0) {

                double percentage =
                        (presentToday * 100.0)
                                / totalAttendance;

                attendanceToday =
                        Math.round(percentage * 100.0)
                                / 100.0;
            }

            // Fee Summary

            totalFees =
                    studentFeeRepository
                            .sumTotalFees(academicYearId);

            collectedFees =
                    studentFeeRepository
                            .sumCollectedFees(academicYearId);

            pendingFees =
                    studentFeeRepository
                            .sumPendingFees(academicYearId);
        }

        // Upcoming College Events

        long upcomingEvents =
                collegeEventRepository
                        .countByStatusAndStartDateTimeAfter(
                                EventStatus.PUBLISHED,
                                now
                        );

        // Return Dashboard Summary

        return new DashboardSummaryResponse(

                totalStudents,
                totalFaculty,
                totalEmployees,
                totalDepartments,

                presentToday,
                absentToday,
                attendanceToday,

                totalFees,
                collectedFees,
                pendingFees,

                upcomingEvents,

                academicYearId,
                academicYear
        );
    }
}
