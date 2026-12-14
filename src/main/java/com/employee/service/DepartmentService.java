package com.employee.service;

import com.employee.dao.DepartmentDAO;
import com.employee.model.Department;
import com.employee.util.InputValidator;

import java.util.List;

/**
 * Business logic layer for managing departments.
 */
public class DepartmentService {

    private final DepartmentDAO departmentDAO;

    public DepartmentService() {
        this(new DepartmentDAO());
    }

    public DepartmentService(DepartmentDAO departmentDAO) {
        this.departmentDAO = departmentDAO;
    }

    public Department addDepartment(Department department) {
        validateDepartmentFields(department);
        return departmentDAO.addDepartment(department);
    }

    public List<Department> getAllDepartments() {
        return departmentDAO.getAllDepartments();
    }

    public Department getDepartmentById(int departmentId) {
        InputValidator.validateDepartmentId(departmentId);
        return departmentDAO.getDepartmentById(departmentId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Department with ID " + departmentId + " was not found."));
    }

    public void updateDepartment(Department department) {
        if (department == null) {
            throw new IllegalArgumentException("Department must not be null.");
        }
        InputValidator.validateDepartmentId(department.getDepartmentId());
        validateDepartmentFields(department);

        // Ensure department exists before updating
        getDepartmentById(department.getDepartmentId());

        boolean updated = departmentDAO.updateDepartment(department);
        if (!updated) {
            throw new IllegalArgumentException(
                    "Department with ID " + department.getDepartmentId() + " was not found.");
        }
    }

    public void deleteDepartment(int departmentId) {
        InputValidator.validateDepartmentId(departmentId);

        // Ensure department exists before checking employees
        getDepartmentById(departmentId);

        int assignedEmployees = departmentDAO.getEmployeeCountByDepartment(departmentId);
        if (assignedEmployees > 0) {
            throw new IllegalStateException(
                    "Cannot delete department ID " + departmentId + " because "
                    + assignedEmployees + " employee(s) are assigned to it.");
        }

        boolean deleted = departmentDAO.deleteDepartment(departmentId);
        if (!deleted) {
            throw new IllegalArgumentException("Department with ID " + departmentId + " was not found.");
        }
    }

    private void validateDepartmentFields(Department department) {
        if (department == null) {
            throw new IllegalArgumentException("Department must not be null.");
        }
        department.setDepartmentName(
                InputValidator.requireNonBlank(department.getDepartmentName(), "Department name"));
        department.setLocation(
                InputValidator.requireNonBlank(department.getLocation(), "Department location"));
    }
}
