package com.employee.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class EmployeeRequestDto {
    @NotNull
    public Integer empNo;

    @NotBlank
    public String name;

    @NotNull
    public LocalDate dob;

    @Email
    public String email;

    @NotNull
    public Long departmentId;

    @NotNull
    public Long sectionId;

    @NotNull
    @DecimalMin("0.0")
    public BigDecimal basicSalary;

    @DecimalMin("0.0")
    public BigDecimal travelAllowance;

    @DecimalMin("0.0")
    public BigDecimal otherAllowance;

    public Boolean active;
}


