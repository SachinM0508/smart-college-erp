package com.college.erp.service;

import com.college.erp.dto.EmployeeCreateRequest;
import com.college.erp.dto.EmployeeResponse;
import com.college.erp.entity.*;
import com.college.erp.exception.ResourceAlreadyExistsException;
import com.college.erp.exception.ValidationException;
import com.college.erp.repository.DepartmentRepository;
import com.college.erp.repository.DesignationRepository;
import com.college.erp.repository.EmployeeRepository;
import com.college.erp.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final DesignationRepository designationRepository;
    private final PasswordEncoder passwordEncoder;
    private final NotificationService notificationService;

    public EmployeeService(
            EmployeeRepository employeeRepository,
            UserRepository userRepository,
            DepartmentRepository departmentRepository,
            DesignationRepository designationRepository,
            PasswordEncoder passwordEncoder,
            NotificationService notificationService) {

        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.designationRepository = designationRepository;
        this.passwordEncoder = passwordEncoder;
        this.notificationService = notificationService;
    }

    // =========================================================
    // Create Employee + User Account
    // =========================================================

    @Transactional
    public EmployeeResponse createEmployee(EmployeeCreateRequest request) {

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ResourceAlreadyExistsException("Email already exists");
        }

        if (employeeRepository.existsByEmployeeId(request.getEmployeeId())) {
            throw new ResourceAlreadyExistsException("Employee ID already exists");
        }

        if (employeeRepository.existsByAadhar(request.getAadhar())) {
            throw new ResourceAlreadyExistsException("Aadhar already exists");
        }

        if (employeeRepository.existsByPanNumber(request.getPanNumber())) {
            throw new ResourceAlreadyExistsException("PAN number already exists");
        }

        // Check password confirmation
        if (request.getPassword() == null ||
                request.getConfirmPassword() == null) {

            throw new ValidationException(
                    "Password and confirm password are required");
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new ValidationException("Passwords do not match");
        }

        // Find Department
        Department department = departmentRepository
                .findById(request.getDepartmentId())
                .orElseThrow(() ->
                        new RuntimeException("Department not found"));

        // Find Designation
        Designation designation = designationRepository
                .findById(request.getDesignationId())
                .orElseThrow(() ->
                        new RuntimeException("Designation not found"));

        // Create User
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.EMPLOYEE);

        User savedUser = userRepository.save(user);

        // Create Employee
        Employee employee = new Employee();

        employee.setEmployeeId(request.getEmployeeId());
        employee.setName(request.getName());
        employee.setPhone(request.getPhone());
        employee.setAddress(request.getAddress());
        employee.setDateOfBirth(request.getDateOfBirth());
        employee.setGender(request.getGender());
        employee.setBloodGroup(request.getBloodGroup());
        employee.setPhoto(request.getPhoto());
        employee.setAadhar(request.getAadhar());

        employee.setDepartment(department);
        employee.setDesignation(designation);
        employee.setEmployeeType(request.getEmployeeType());
        employee.setJoiningDate(request.getJoiningDate());
        employee.setStatus(request.getStatus());
        employee.setQualification(request.getQualification());
        employee.setExperience(request.getExperience());

        employee.setBasicSalary(request.getBasicSalary());
        employee.setPayGrade(request.getPayGrade());
        employee.setBankAccountNumber(request.getBankAccountNumber());
        employee.setIfscCode(request.getIfscCode());
        employee.setPanNumber(request.getPanNumber());
        employee.setSalaryMode(request.getSalaryMode());

        Employee savedEmployee = employeeRepository.save(employee);

        notificationService.notifyRole(
                Role.ADMIN,
                "New Employee Registered",
                "A new employee, " + savedEmployee.getName()
                        + " (" + savedEmployee.getEmployeeId()
                        + "), has been registered successfully.",
                NotificationType.EMPLOYEE,
                savedEmployee.getId()
        );

        return convertToResponse(savedEmployee);
    }

    // =========================================================
    // Update Employee + Linked User Account
    // =========================================================

    @Transactional
    public EmployeeResponse updateEmployee(
            Long id,
            EmployeeCreateRequest request) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Employee not found"));

        // Check duplicate Employee ID
        if (employeeRepository.existsByEmployeeIdAndIdNot(
                request.getEmployeeId(), id)) {

            throw new ResourceAlreadyExistsException(
                    "Employee ID already exists");
        }

        // Check duplicate Aadhar
        if (employeeRepository.existsByAadharAndIdNot(
                request.getAadhar(), id)) {

            throw new ResourceAlreadyExistsException(
                    "Aadhar already exists");
        }

        // Check duplicate PAN
        if (employeeRepository.existsByPanNumberAndIdNot(
                request.getPanNumber(), id)) {

            throw new ResourceAlreadyExistsException(
                    "PAN number already exists");
        }

        // Find Department
        Department department = departmentRepository
                .findById(request.getDepartmentId())
                .orElseThrow(() ->
                        new RuntimeException("Department not found"));

        // Find Designation
        Designation designation = designationRepository
                .findById(request.getDesignationId())
                .orElseThrow(() ->
                        new RuntimeException("Designation not found"));

        // =====================================================
        // Update Employee Information
        // =====================================================

        employee.setEmployeeId(request.getEmployeeId());
        employee.setName(request.getName());
        employee.setPhone(request.getPhone());
        employee.setAddress(request.getAddress());
        employee.setDateOfBirth(request.getDateOfBirth());
        employee.setGender(request.getGender());
        employee.setBloodGroup(request.getBloodGroup());
        employee.setPhoto(request.getPhoto());
        employee.setAadhar(request.getAadhar());

        employee.setDepartment(department);
        employee.setDesignation(designation);
        employee.setEmployeeType(request.getEmployeeType());
        employee.setJoiningDate(request.getJoiningDate());
        employee.setStatus(request.getStatus());
        employee.setQualification(request.getQualification());
        employee.setExperience(request.getExperience());

        employee.setBasicSalary(request.getBasicSalary());
        employee.setPayGrade(request.getPayGrade());
        employee.setBankAccountNumber(request.getBankAccountNumber());
        employee.setIfscCode(request.getIfscCode());
        employee.setPanNumber(request.getPanNumber());
        employee.setSalaryMode(request.getSalaryMode());

        // =====================================================
        // Update Linked User Account
        // =====================================================

        User user = employee.getUser();

        if (user != null) {

            // Update email only if changed
            if (request.getEmail() != null &&
                    !request.getEmail().equals(user.getEmail())) {

                if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                    throw new ResourceAlreadyExistsException(
                            "Email already exists");
                }

                user.setEmail(request.getEmail());
            }

            // Update password only when provided
            if (request.getPassword() != null &&
                    !request.getPassword().isBlank()) {

                if (request.getConfirmPassword() == null ||
                        !request.getPassword()
                                .equals(request.getConfirmPassword())) {

                    throw new ValidationException(
                            "Passwords do not match");
                }

                user.setPassword(
                        passwordEncoder.encode(request.getPassword()));
            }

            userRepository.save(user);
        }

        Employee updatedEmployee =
                employeeRepository.save(employee);

        return convertToResponse(updatedEmployee);
    }

    // =========================================================
    // Convert Employee → Response
    // =========================================================

    public EmployeeResponse convertToResponse(Employee employee) {

        EmployeeResponse response = new EmployeeResponse();

        response.setId(employee.getId());
        response.setEmployeeId(employee.getEmployeeId());
        response.setName(employee.getName());
        response.setPhone(employee.getPhone());
        response.setAddress(employee.getAddress());
        response.setDateOfBirth(employee.getDateOfBirth());
        response.setGender(employee.getGender());
        response.setBloodGroup(employee.getBloodGroup());
        response.setPhoto(employee.getPhoto());
        response.setAadhar(employee.getAadhar());

        response.setDepartment(employee.getDepartment());
        response.setDesignation(employee.getDesignation());

        response.setEmployeeType(employee.getEmployeeType());
        response.setJoiningDate(employee.getJoiningDate());
        response.setStatus(employee.getStatus());
        response.setQualification(employee.getQualification());
        response.setExperience(employee.getExperience());

        response.setBasicSalary(employee.getBasicSalary());
        response.setPayGrade(employee.getPayGrade());
        response.setBankAccountNumber(employee.getBankAccountNumber());
        response.setIfscCode(employee.getIfscCode());
        response.setPanNumber(employee.getPanNumber());
        response.setSalaryMode(employee.getSalaryMode());

        // Only send safe User information
        if (employee.getUser() != null) {
            response.setEmail(employee.getUser().getEmail());
            response.setRole(employee.getUser().getRole());
        }

        return response;
    }

    // =========================================================
    // Get All Employees
    // =========================================================

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    // =========================================================
    // Get Employee By ID
    // =========================================================

    public Optional<Employee> getEmployeeById(Long id) {
        return employeeRepository.findById(id);
    }

    // =========================================================
    // Delete Employee + Linked User
    // =========================================================

    @Transactional
    public void deleteEmployee(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Employee not found"));

        User user = employee.getUser();

        employeeRepository.delete(employee);

        if (user != null) {
            userRepository.delete(user);
        }
    }
}