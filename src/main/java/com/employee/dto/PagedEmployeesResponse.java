package com.employee.dto;

import java.math.BigDecimal;
import java.util.List;

public class PagedEmployeesResponse {
    public List<EmployeeResponseDto> content;
    public int page;
    public int size;
    public long totalElements;
    public int totalPages;
    public boolean last;
    public BigDecimal pageTotalSalary; // sum of total salaries in this page
}


