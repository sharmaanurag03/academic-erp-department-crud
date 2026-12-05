package com.erp.department.service;

import com.erp.department.dto.DepartmentRequest;
import com.erp.department.dto.DepartmentResponse;
import com.erp.department.dto.EmployeeResponse;
import com.erp.department.entity.Department;
import com.erp.department.exception.BusinessRuleException;
import com.erp.department.exception.ResourceNotFoundException;
import com.erp.department.repository.DepartmentRepository;
import com.erp.department.repository.EmployeeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    public DepartmentService(DepartmentRepository departmentRepository, EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAll() {
        return departmentRepository.findAll(Sort.by("departmentId")).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponse getById(Integer id) {
        return toResponse(find(id));
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> getEmployees(Integer id) {
        find(id); // 404 if the department does not exist
        return employeeRepository.findByDepartment_DepartmentIdOrderByEmployeeId(id).stream()
                .map(EmployeeResponse::from).toList();
    }

    @Transactional
    public DepartmentResponse create(DepartmentRequest request) {
        String name = request.name().trim();
        if (departmentRepository.existsByNameIgnoreCase(name)) {
            throw new BusinessRuleException("A department named '" + name + "' already exists");
        }
        Department d = new Department();
        d.setName(name);
        d.setCapacity(request.capacity());
        return toResponse(departmentRepository.save(d));
    }

    @Transactional
    public DepartmentResponse update(Integer id, DepartmentRequest request) {
        Department d = find(id);
        String name = request.name().trim();
        if (departmentRepository.existsByNameIgnoreCaseAndDepartmentIdNot(name, id)) {
            throw new BusinessRuleException("A department named '" + name + "' already exists");
        }
        long employees = employeeRepository.countByDepartment_DepartmentId(id);
        if (request.capacity() < employees) {
            throw new BusinessRuleException("Capacity cannot be less than the current number of employees ("
                    + employees + ")");
        }
        d.setName(name);
        d.setCapacity(request.capacity());
        return toResponse(departmentRepository.save(d));
    }

    @Transactional
    public void delete(Integer id) {
        Department d = find(id);
        long employees = employeeRepository.countByDepartment_DepartmentId(id);
        if (employees > 0) {
            throw new BusinessRuleException("Cannot delete department '" + d.getName() + "': it still has "
                    + employees + " employee(s). Move or remove them first.");
        }
        departmentRepository.delete(d);
    }

    private Department find(Integer id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department with id " + id + " not found"));
    }

    private DepartmentResponse toResponse(Department d) {
        return new DepartmentResponse(d.getDepartmentId(), d.getName(), d.getCapacity(),
                employeeRepository.countByDepartment_DepartmentId(d.getDepartmentId()));
    }
}
