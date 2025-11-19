package com.employee.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class EmployeeResponseDto {
    public Long id;
    public Integer empNo;
    public String name;
    public LocalDate dob;
    public Integer age;
    public String email;
    public Long departmentId;
    public String departmentName;
    public Long sectionId;
    public String sectionName;
    public BigDecimal basicSalary;
    public BigDecimal travelAllowance;
    public BigDecimal otherAllowance;
    public BigDecimal totalSalary;
    public boolean active;
    public boolean deleted;
    public LocalDateTime createdDatetime;
    public LocalDateTime modifiedDatetime;
    public String createdUser;
    public String modifiedUser;
}


