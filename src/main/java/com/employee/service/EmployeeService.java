package com.employee.service;

import com.employee.dao.DepartmentDAO;
import com.employee.dao.EmployeeDAO;
import com.employee.exception.EmployeeNotFoundException;
import com.employee.model.Employee;
import com.employee.util.InputValidator;

import java.math.BigDecimal;
import java.util.List;

/**
 * Business logic layer for managing employees.
 * Validates inputs and enforces domain rules before delegating to DAOs.
 */
public class EmployeeService {

    private final EmployeeDAO employeeDAO;
    private final DepartmentDAO departmentDAO;

    public EmployeeService() {
        this(new EmployeeDAO(), new DepartmentDAO());
    }

    public EmployeeService(EmployeeDAO employeeDAO, DepartmentDAO departmentDAO) {
        this.employeeDAO = employeeDAO;
        this.departmentDAO = departmentDAO;
    }

    public Employee addEmployee(Employee employee) {
        validateEmployeeFields(employee);
        ensureDepartmentExists(employee.getDepartmentId());
        return employeeDAO.addEmployee(employee);
    }

    public List<Employee> getAllEmployees() {
        return employeeDAO.getAllEmployees();
    }

    public Employee getEmployeeById(int employeeId) {
        InputValidator.validateEmployeeId(employeeId);
        return employeeDAO.getEmployeeById(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId));
    }

    public List<Employee> searchEmployeesByName(String name) {
        String trimmedName = InputValidator.requireNonBlank(name, "Search name");
        return employeeDAO.searchEmployeesByName(trimmedName);
    }

    public void updateEmployee(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee must not be null.");
        }
        InputValidator.validateEmployeeId(employee.getEmployeeId());
        validateEmployeeFields(employee);

        ensureEmployeeExists(employee.getEmployeeId());
        ensureDepartmentExists(employee.getDepartmentId());

        boolean updated = employeeDAO.updateEmployee(employee);
        if (!updated) {
            throw new EmployeeNotFoundException(employee.getEmployeeId());
        }
    }

    public void updateEmployeeSalary(int employeeId, BigDecimal salary) {
        InputValidator.validateEmployeeId(employeeId);
        InputValidator.validateSalary(salary);
        ensureEmployeeExists(employeeId);

        boolean updated = employeeDAO.updateEmployeeSalary(employeeId, salary);
        if (!updated) {
            throw new EmployeeNotFoundException(employeeId);
        }
    }

    public void deleteEmployee(int employeeId) {
        InputValidator.validateEmployeeId(employeeId);
        ensureEmployeeExists(employeeId);

        boolean deleted = employeeDAO.deleteEmployee(employeeId);
        if (!deleted) {
            throw new EmployeeNotFoundException(employeeId);
        }
    }

    public List<Employee> getEmployeesByDepartment(int departmentId) {
        InputValidator.validateDepartmentId(departmentId);
        ensureDepartmentExists(departmentId);
        return employeeDAO.getEmployeesByDepartment(departmentId);
    }

    public List<Employee> getEmployeesBySalaryRange(BigDecimal min, BigDecimal max) {
        InputValidator.validateSalaryRange(min, max);
        return employeeDAO.getEmployeesBySalaryRange(min, max);
    }

    private void validateEmployeeFields(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee must not be null.");
        }
        employee.setFirstName(InputValidator.requireNonBlank(employee.getFirstName(), "First name"));
        employee.setLastName(InputValidator.requireNonBlank(employee.getLastName(), "Last name"));
        employee.setEmail(InputValidator.validateEmail(employee.getEmail()));
        InputValidator.validateSalary(employee.getSalary());
        InputValidator.validateHireDate(employee.getHireDate());
        InputValidator.validateDepartmentId(employee.getDepartmentId());
    }

    private void ensureEmployeeExists(int employeeId) {
        if (employeeDAO.getEmployeeById(employeeId).isEmpty()) {
            throw new EmployeeNotFoundException(employeeId);
        }
    }

    private void ensureDepartmentExists(int departmentId) {
        if (departmentDAO.getDepartmentById(departmentId).isEmpty()) {
            throw new IllegalArgumentException("Department with ID " + departmentId + " does not exist.");
        }
    }
}
