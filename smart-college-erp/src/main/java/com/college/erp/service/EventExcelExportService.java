
package com.college.erp.service;

import com.college.erp.entity.*;
import com.college.erp.exception.ResourceNotFoundException;
import com.college.erp.repository.CollegeEventRepository;
import com.college.erp.repository.EventRegistrationRepository;
import com.college.erp.repository.EventRegistrationMemberRepository;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.college.erp.entity.EventAttendanceStatus;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Service
public class EventExcelExportService {

    private final CollegeEventRepository eventRepository;
    private final EventRegistrationRepository registrationRepository;
    private final EventRegistrationMemberRepository memberRepository;

    public EventExcelExportService(
            CollegeEventRepository eventRepository,
            EventRegistrationRepository registrationRepository,
            EventRegistrationMemberRepository memberRepository) {

        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional(readOnly = true)
    public byte[] exportParticipantReport(Long eventId) throws IOException {

        CollegeEvent event = eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Event not found"));

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            createRegistrationSheet(
                    workbook,
                    event,
                    EventRegistrationStatus.REGISTERED,
                    "Active Registrations"
            );

            createRegistrationSheet(
                    workbook,
                    event,
                    EventRegistrationStatus.CANCELLED,
                    "Cancelled Registrations"
            );

            workbook.write(outputStream);

            return outputStream.toByteArray();
        }
    }


    @Transactional(readOnly = true)
    public byte[] exportAttendanceReport(Long eventId) throws IOException {

        CollegeEvent event = eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Event not found"));

        List<EventRegistrationMember> members =
                memberRepository.findByRegistrationEventIdAndRegistrationStatus(
                        eventId,
                        EventRegistrationStatus.REGISTERED
                );

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Attendance Report");

            // Event information
            Row eventRow = sheet.createRow(0);
            eventRow.createCell(0).setCellValue("Event Name");
            eventRow.createCell(1).setCellValue(event.getEventName());

            Row eventIdRow = sheet.createRow(1);
            eventIdRow.createCell(0).setCellValue("Event ID");
            eventIdRow.createCell(1).setCellValue(event.getId());

            // Attendance summary
            long present = members.stream()
                    .filter(m -> m.getAttendanceStatus()
                            == EventAttendanceStatus.PRESENT)
                    .count();

            long absent = members.stream()
                    .filter(m -> m.getAttendanceStatus()
                            == EventAttendanceStatus.ABSENT)
                    .count();

            long notMarked = members.stream()
                    .filter(m -> m.getAttendanceStatus()
                            == EventAttendanceStatus.NOT_MARKED)
                    .count();

            long totalMarked = present + absent;

            double percentage = totalMarked == 0
                    ? 0.0
                    : Math.round(present * 10000.0 / totalMarked) / 100.0;

            Row summaryHeader = sheet.createRow(3);
            summaryHeader.createCell(0).setCellValue("Total Registered");
            summaryHeader.createCell(1).setCellValue("Present");
            summaryHeader.createCell(2).setCellValue("Absent");
            summaryHeader.createCell(3).setCellValue("Not Marked");
            summaryHeader.createCell(4).setCellValue("Attendance Percentage");

            Row summaryData = sheet.createRow(4);
            summaryData.createCell(0).setCellValue(members.size());
            summaryData.createCell(1).setCellValue(present);
            summaryData.createCell(2).setCellValue(absent);
            summaryData.createCell(3).setCellValue(notMarked);
            summaryData.createCell(4).setCellValue(percentage);

            // Participant details
            String[] headers = {
                    "Student ID",
                    "Student Code",
                    "Student Name",
                    "Registration ID",
                    "Attendance Status"
            };

            Row headerRow = sheet.createRow(7);

            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }

            int rowIndex = 8;

            for (EventRegistrationMember member : members) {

                Row row = sheet.createRow(rowIndex++);

                row.createCell(0).setCellValue(
                        member.getStudent().getId());

                row.createCell(1).setCellValue(
                        member.getStudent().getStudentId());

                row.createCell(2).setCellValue(
                        member.getStudent().getName());

                row.createCell(3).setCellValue(
                        member.getRegistration().getId());

                row.createCell(4).setCellValue(
                        member.getAttendanceStatus().name());
            }

            // Format columns
            for (int i = 0; i < 5; i++) {
                sheet.autoSizeColumn(i);
            }

            sheet.createFreezePane(0, 8);

            workbook.write(outputStream);

            return outputStream.toByteArray();
        }
    }


    private void createRegistrationSheet(
            Workbook workbook,
            CollegeEvent event,
            EventRegistrationStatus status,
            String sheetName) {

        Sheet sheet = workbook.createSheet(sheetName);

        String[] headers = {
                "Registration ID",
                "Registration Type",
                "Team Name",
                "Team Leader",
                "Registration Status",
                "Registered At",
                "Student ID",
                "Student Code",
                "Student Name",
                "Attendance Status"
        };

        // Header style
        CellStyle headerStyle = workbook.createCellStyle();

        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(
                IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Event information
        Row eventRow = sheet.createRow(0);
        eventRow.createCell(0).setCellValue("Event Name");
        eventRow.createCell(1).setCellValue(event.getEventName());

        Row eventIdRow = sheet.createRow(1);
        eventIdRow.createCell(0).setCellValue("Event ID");
        eventIdRow.createCell(1).setCellValue(event.getId());

        // Table headers
        Row headerRow = sheet.createRow(3);

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        List<EventRegistration> registrations =
                registrationRepository.findByEventIdAndStatus(
                        event.getId(), status);

        int rowIndex = 4;

        for (EventRegistration registration : registrations) {

            List<EventRegistrationMember> members =
                    memberRepository.findByRegistrationId(
                            registration.getId());

            for (EventRegistrationMember member : members) {

                Row row = sheet.createRow(rowIndex++);

                row.createCell(0).setCellValue(registration.getId());

                row.createCell(1).setCellValue(
                        registration.getRegistrationType().name());

                row.createCell(2).setCellValue(
                        registration.getTeamName() == null
                                ? "-"
                                : registration.getTeamName());

                row.createCell(3).setCellValue(
                        registration.getTeamLeader().getName());

                row.createCell(4).setCellValue(
                        registration.getStatus().name());

                row.createCell(5).setCellValue(
                        registration.getRegisteredAt().toString());

                row.createCell(6).setCellValue(
                        member.getStudent().getId());

                row.createCell(7).setCellValue(
                        member.getStudent().getStudentId());

                row.createCell(8).setCellValue(
                        member.getStudent().getName());

                row.createCell(9).setCellValue(
                        member.getAttendanceStatus().name());
            }
        }

        // Format columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        sheet.createFreezePane(0, 4);
    }
}
