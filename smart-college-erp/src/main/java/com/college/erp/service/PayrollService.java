package com.college.erp.service;

import com.college.erp.dto.PayrollCreateRequest;
import com.college.erp.dto.PayrollResponse;
import com.college.erp.entity.Employee;
import com.college.erp.entity.Faculty;
import com.college.erp.entity.Payroll;
import com.college.erp.entity.PayrollType;
import com.college.erp.repository.EmployeeRepository;
import com.college.erp.repository.FacultyRepository;
import com.college.erp.repository.PayrollRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.college.erp.exception.ResourceAlreadyExistsException;
import com.college.erp.exception.ResourceNotFoundException;
import com.college.erp.entity.NotificationType;
import com.college.erp.entity.User;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PayrollService {

    private final PayrollRepository payrollRepository;
    private final FacultyRepository facultyRepository;
    private final EmployeeRepository employeeRepository;
    private final NotificationService notificationService;

    public PayrollService(
            PayrollRepository payrollRepository,
            FacultyRepository facultyRepository,
            EmployeeRepository employeeRepository,
            NotificationService notificationService) {

        this.payrollRepository = payrollRepository;
        this.facultyRepository = facultyRepository;
        this.employeeRepository = employeeRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public PayrollResponse createPayroll(PayrollCreateRequest request) {

        validateRequest(request);

        if (payrollRepository
                .existsByPersonTypeAndPersonIdAndPayrollMonthAndPayrollYear(
                        request.getPersonType(),
                        request.getPersonId(),
                        request.getPayrollMonth(),
                        request.getPayrollYear())) {

            throw new ResourceAlreadyExistsException(
                    "Payroll already exists for this person for the selected month and year");
        }

        validatePerson(request.getPersonType(), request.getPersonId());

        Payroll payroll = new Payroll();

        payroll.setPersonType(request.getPersonType());
        payroll.setPersonId(request.getPersonId());
        payroll.setPayrollMonth(request.getPayrollMonth());
        payroll.setPayrollYear(request.getPayrollYear());

        payroll.setBasicSalary(request.getBasicSalary());

        BigDecimal allowances = request.getAllowances() != null
                ? request.getAllowances()
                : BigDecimal.ZERO;

        BigDecimal deductions = request.getDeductions() != null
                ? request.getDeductions()
                : BigDecimal.ZERO;

        payroll.setAllowances(allowances);
        payroll.setDeductions(deductions);

        calculateSalary(payroll);

        payroll.setStatus(request.getStatus());
        payroll.setPaymentDate(request.getPaymentDate());
        payroll.setRemarks(request.getRemarks());

        Payroll savedPayroll = payrollRepository.save(payroll);

        notifyPayrollRecipient(savedPayroll);

        return convertToResponse(savedPayroll);
    }

    public List<PayrollResponse> getAllPayrolls() {

        return payrollRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public PayrollResponse getPayrollById(Long id) {
        Payroll payroll = payrollRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payroll not found"));

        return convertToResponse(payroll);
    }

    public List<PayrollResponse> getPayrollByPerson(
            PayrollType personType,
            Long personId) {

        validatePerson(personType, personId);

        return payrollRepository
                .findByPersonTypeAndPersonId(personType, personId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public List<PayrollResponse> getPayrollByMonth(
            Integer month,
            Integer year) {

        if (month == null || month < 1 || month > 12) {
            throw new RuntimeException(
                    "Payroll month must be between 1 and 12");
        }

        if (year == null || year < 2000) {
            throw new RuntimeException(
                    "Invalid payroll year");
        }

        return payrollRepository
                .findByPayrollMonthAndPayrollYear(month, year)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional
    public PayrollResponse updatePayroll(
            Long id,
            PayrollCreateRequest request) {

        validateRequest(request);

        Payroll payroll = payrollRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Payroll not found"));

        validatePerson(request.getPersonType(), request.getPersonId());

        boolean duplicateExists =
                payrollRepository
                        .existsByPersonTypeAndPersonIdAndPayrollMonthAndPayrollYear(
                                request.getPersonType(),
                                request.getPersonId(),
                                request.getPayrollMonth(),
                                request.getPayrollYear());

        if (duplicateExists) {

            Payroll existingPayroll = payrollRepository
                    .findById(id)
                    .orElse(null);

            if (existingPayroll == null
                    || !existingPayroll.getPersonType()
                    .equals(request.getPersonType())
                    || !existingPayroll.getPersonId()
                    .equals(request.getPersonId())
                    || !existingPayroll.getPayrollMonth()
                    .equals(request.getPayrollMonth())
                    || !existingPayroll.getPayrollYear()
                    .equals(request.getPayrollYear())) {

                throw new ResourceAlreadyExistsException(
                        "Payroll already exists for this person for the selected month and year");
            }
        }

        payroll.setPersonType(request.getPersonType());
        payroll.setPersonId(request.getPersonId());
        payroll.setPayrollMonth(request.getPayrollMonth());
        payroll.setPayrollYear(request.getPayrollYear());

        payroll.setBasicSalary(request.getBasicSalary());

        BigDecimal allowances = request.getAllowances() != null
                ? request.getAllowances()
                : BigDecimal.ZERO;

        BigDecimal deductions = request.getDeductions() != null
                ? request.getDeductions()
                : BigDecimal.ZERO;

        payroll.setAllowances(allowances);
        payroll.setDeductions(deductions);

        calculateSalary(payroll);

        payroll.setStatus(request.getStatus());
        payroll.setPaymentDate(request.getPaymentDate());
        payroll.setRemarks(request.getRemarks());

        Payroll updatedPayroll = payrollRepository.save(payroll);

        return convertToResponse(updatedPayroll);
    }

    @Transactional
    public void deletePayroll(Long id) {

        if (!payrollRepository.existsById(id)) {
            throw new RuntimeException("Payroll not found");
        }

        payrollRepository.deleteById(id);
    }

    private void validateRequest(PayrollCreateRequest request) {

        if (request == null) {
            throw new RuntimeException("Payroll request cannot be null");
        }

        if (request.getPersonType() == null) {
            throw new RuntimeException("Person type is required");
        }

        if (request.getPersonId() == null) {
            throw new RuntimeException("Person ID is required");
        }

        if (request.getPayrollMonth() == null
                || request.getPayrollMonth() < 1
                || request.getPayrollMonth() > 12) {

            throw new RuntimeException(
                    "Payroll month must be between 1 and 12");
        }

        if (request.getPayrollYear() == null
                || request.getPayrollYear() < 2000) {

            throw new RuntimeException(
                    "Invalid payroll year");
        }

        if (request.getBasicSalary() == null
                || request.getBasicSalary().compareTo(BigDecimal.ZERO) < 0) {

            throw new RuntimeException(
                    "Basic salary cannot be negative");
        }

        if (request.getAllowances() != null
                && request.getAllowances().compareTo(BigDecimal.ZERO) < 0) {

            throw new RuntimeException(
                    "Allowances cannot be negative");
        }

        if (request.getDeductions() != null
                && request.getDeductions().compareTo(BigDecimal.ZERO) < 0) {

            throw new RuntimeException(
                    "Deductions cannot be negative");
        }

        if (request.getStatus() == null) {
            throw new RuntimeException("Payroll status is required");
        }
    }

    private void validatePerson(
            PayrollType personType,
            Long personId) {

        if (personType == PayrollType.FACULTY) {

            if (!facultyRepository.existsById(personId)) {
                throw new RuntimeException("Faculty not found");
            }

        } else if (personType == PayrollType.EMPLOYEE) {

            if (!employeeRepository.existsById(personId)) {
                throw new RuntimeException("Employee not found");
            }
        }
    }

    private void calculateSalary(Payroll payroll) {

        BigDecimal grossSalary =
                payroll.getBasicSalary()
                        .add(payroll.getAllowances());

        BigDecimal netSalary =
                grossSalary.subtract(payroll.getDeductions());

        if (netSalary.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException(
                    "Deductions cannot exceed gross salary");
        }

        payroll.setGrossSalary(grossSalary);
        payroll.setNetSalary(netSalary);
    }

    private PayrollResponse convertToResponse(Payroll payroll) {

        PayrollResponse response = new PayrollResponse();

        response.setId(payroll.getId());

        response.setPersonType(payroll.getPersonType());
        response.setPersonId(payroll.getPersonId());

        if (payroll.getPersonType() == PayrollType.FACULTY) {

            Faculty faculty = facultyRepository
                    .findById(payroll.getPersonId())
                    .orElse(null);

            if (faculty != null) {
                response.setPersonName(faculty.getName());
                response.setPersonCode(faculty.getFacultyId());
            }

        } else if (payroll.getPersonType() == PayrollType.EMPLOYEE) {

            Employee employee = employeeRepository
                    .findById(payroll.getPersonId())
                    .orElse(null);

            if (employee != null) {
                response.setPersonName(employee.getName());
                response.setPersonCode(employee.getEmployeeId());
            }
        }

        response.setPayrollMonth(payroll.getPayrollMonth());
        response.setPayrollYear(payroll.getPayrollYear());

        response.setBasicSalary(payroll.getBasicSalary());
        response.setAllowances(payroll.getAllowances());
        response.setDeductions(payroll.getDeductions());
        response.setGrossSalary(payroll.getGrossSalary());
        response.setNetSalary(payroll.getNetSalary());

        response.setStatus(payroll.getStatus());
        response.setPaymentDate(payroll.getPaymentDate());
        response.setRemarks(payroll.getRemarks());

        return response;
    }
    private void notifyPayrollRecipient(Payroll payroll) {

        User recipient = null;

        if (payroll.getPersonType() == PayrollType.FACULTY) {

            recipient = facultyRepository
                    .findById(payroll.getPersonId())
                    .map(Faculty::getUser)
                    .orElse(null);

        } else if (payroll.getPersonType() == PayrollType.EMPLOYEE) {

            recipient = employeeRepository
                    .findById(payroll.getPersonId())
                    .map(Employee::getUser)
                    .orElse(null);
        }

        if (recipient == null) {
            return;
        }

        String month = java.time.Month
                .of(payroll.getPayrollMonth())
                .getDisplayName(
                        java.time.format.TextStyle.FULL,
                        java.util.Locale.ENGLISH
                );

        notificationService.createNotification(
                recipient.getId(),
                "Payroll Generated",
                "Your payroll for " + month
                        + " " + payroll.getPayrollYear()
                        + " has been generated. "
                        + "Check the Payroll section for details.",
                NotificationType.PAYROLL,
                payroll.getId()
        );
    }
}