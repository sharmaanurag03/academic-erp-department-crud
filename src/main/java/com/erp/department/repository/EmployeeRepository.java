package com.erp.department.repository;

import com.erp.department.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
    List<Employee> findByDepartment_DepartmentIdOrderByEmployeeId(Integer departmentId);
    long countByDepartment_DepartmentId(Integer departmentId);
}
