package com.erp.department.dto;

import com.erp.department.entity.Employee;

public record EmployeeResponse(Integer employeeId, String firstName, String lastName,
                               String email, String title, String photographPath) {
    public static EmployeeResponse from(Employee e) {
        return new EmployeeResponse(e.getEmployeeId(), e.getFirstName(), e.getLastName(),
                e.getEmail(), e.getTitle(), e.getPhotographPath());
    }
}
