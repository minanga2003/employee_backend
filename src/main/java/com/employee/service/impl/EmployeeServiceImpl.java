package com.employee.service.impl;

import com.employee.dto.EmployeeRequestDto;
import com.employee.dto.EmployeeResponseDto;
import com.employee.dto.PagedEmployeesResponse;
import com.employee.model.Department;
import com.employee.model.Employee;
import com.employee.model.Section;
import com.employee.repository.DepartmentRepository;
import com.employee.repository.EmployeeRepository;
import com.employee.repository.SectionRepository;
import com.employee.service.EmployeeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final SectionRepository sectionRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository,
                               DepartmentRepository departmentRepository,
                               SectionRepository sectionRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.sectionRepository = sectionRepository;
    }

    @Override
    public PagedEmployeesResponse search(Boolean active, Long departmentId, Long sectionId, String q, int page, int size, String sort) {
        Sort sortBy = (sort == null || sort.isBlank()) ? Sort.by("empNo").ascending() : Sort.by(sort);
        Pageable pageable = PageRequest.of(page, size, sortBy);
        Page<Employee> pageResult = employeeRepository.search(active, departmentId, sectionId, normalizeQuery(q), pageable);

        PagedEmployeesResponse response = new PagedEmployeesResponse();
        response.content = pageResult.getContent().stream().map(this::toDto).collect(Collectors.toList());
        response.page = pageResult.getNumber();
        response.size = pageResult.getSize();
        response.totalElements = pageResult.getTotalElements();
        response.totalPages = pageResult.getTotalPages();
        response.last = pageResult.isLast();
        response.pageTotalSalary = response.content.stream()
                .map(d -> d.totalSalary)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return response;
    }

    @Override
    public EmployeeResponseDto get(Long id) {
        Employee employee = employeeRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        return toDto(employee);
    }

    @Override
    public EmployeeResponseDto create(EmployeeRequestDto request) {
        validateAge(request.dob);
        if (employeeRepository.existsByEmpNo(request.empNo)) {
            throw new IllegalArgumentException("This employee number has already been used");
        }
        Department department = departmentRepository.findById(request.departmentId).orElseThrow(() -> new IllegalArgumentException("Department not found"));
        Section section = sectionRepository.findById(request.sectionId).orElseThrow(() -> new IllegalArgumentException("Section not found"));
        
        // Validate that department and section are active
        if (department.getStatus() == null || department.getStatus() != 1) {
            throw new IllegalArgumentException("Cannot add employee to inactive department");
        }
        if (section.getStatus() == null || section.getStatus() != 1) {
            throw new IllegalArgumentException("Cannot add employee to inactive section");
        }

        Employee employee = new Employee();
        apply(employee, request, department, section);
        Employee saved = employeeRepository.save(employee);
        return toDto(saved);
    }

    @Override
    public EmployeeResponseDto update(Long id, EmployeeRequestDto request) {
        validateAge(request.dob);
        Employee employee = employeeRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        Department department = departmentRepository.findById(request.departmentId).orElseThrow(() -> new IllegalArgumentException("Department not found"));
        Section section = sectionRepository.findById(request.sectionId).orElseThrow(() -> new IllegalArgumentException("Section not found"));
        
        // Validate that department and section are active
        if (department.getStatus() == null || department.getStatus() != 1) {
            throw new IllegalArgumentException("Cannot assign employee to inactive department");
        }
        if (section.getStatus() == null || section.getStatus() != 1) {
            throw new IllegalArgumentException("Cannot assign employee to inactive section");
        }
        
        apply(employee, request, department, section);
        return toDto(employeeRepository.save(employee));
    }

    @Override
    public void delete(Long id) {
        Employee employee = employeeRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        employee.setActive(false);
        employee.setDeleted(true);
        employeeRepository.save(employee);
    }

    private void apply(Employee employee, EmployeeRequestDto request, Department department, Section section) {
        employee.setEmpNo(request.empNo);
        employee.setName(request.name);
        employee.setDob(request.dob);
        employee.setEmail(request.email);
        employee.setDepartment(department);
        employee.setSection(section);
        employee.setBasicSalary(nonNull(request.basicSalary));
        employee.setTravelAllowance(nonNull(request.travelAllowance));
        employee.setOtherAllowance(nonNull(request.otherAllowance));
        if (employee.getId() == null) {
            
            employee.setActive(true);
            employee.setDeleted(false);
        } else {
            boolean active = request.active != null ? request.active : employee.isActive();
            employee.setActive(active);
        }
    }

    private EmployeeResponseDto toDto(Employee e) {
        EmployeeResponseDto d = new EmployeeResponseDto();
        d.id = e.getId();
        d.empNo = e.getEmpNo();
        d.name = e.getName();
        d.dob = e.getDob();
        d.age = calculateAge(e.getDob());
        d.email = e.getEmail();
        d.departmentId = Optional.ofNullable(e.getDepartment()).map(Department::getId).orElse(null);
        d.departmentName = Optional.ofNullable(e.getDepartment()).map(Department::getName).orElse(null);
        d.sectionId = Optional.ofNullable(e.getSection()).map(Section::getId).orElse(null);
        d.sectionName = Optional.ofNullable(e.getSection()).map(Section::getName).orElse(null);
        d.basicSalary = nonNull(e.getBasicSalary());
        d.travelAllowance = nonNull(e.getTravelAllowance());
        d.otherAllowance = nonNull(e.getOtherAllowance());
        d.totalSalary = d.basicSalary.add(d.travelAllowance).add(d.otherAllowance);
        d.active = e.isActive();
        d.deleted = e.isDeleted();
        d.createdDatetime = e.getCreatedDatetime();
        d.modifiedDatetime = e.getModifiedDatetime();
        d.createdUser = e.getCreatedUser();
        d.modifiedUser = e.getModifiedUser();
        return d;
    }

    private static Integer calculateAge(LocalDate dob) {
        if (dob == null) return null;
        return Period.between(dob, LocalDate.now()).getYears();
    }

    private static void validateAge(LocalDate dob) {
        if (dob == null) {
            throw new IllegalArgumentException("Date of birth is required");
        }
        int age = calculateAge(dob);
        if (age < 18) {
            throw new IllegalArgumentException("Employee must be at least 18 years old");
        }
    }

    private static BigDecimal nonNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private static String normalizeQuery(String q) {
        return (q == null || q.isBlank()) ? null : q.trim();
    }
}


