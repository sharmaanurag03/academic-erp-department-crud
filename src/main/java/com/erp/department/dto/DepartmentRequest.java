package com.erp.department.dto;

import jakarta.validation.constraints.*;

public record DepartmentRequest(
        @NotBlank(message = "Department name is required")
        @Size(max = 100, message = "Department name must be at most 100 characters")
        String name,

        @NotNull(message = "Capacity is required")
        @Min(value = 1, message = "Capacity must be at least 1")
        @Max(value = 10000, message = "Capacity must be at most 10000")
        Integer capacity
) {}
