package com.employee.service;

import com.employee.dao.EmployeeDAO;
import com.employee.model.Employee;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

/**
 * Business logic layer for generating organization-wide and department-wise reports.
 * Delegates SQL aggregation queries to EmployeeDAO.
 */
public class ReportService {

    private final EmployeeDAO employeeDAO;

    public ReportService() {
        this(new EmployeeDAO());
    }

    public ReportService(EmployeeDAO employeeDAO) {
        this.employeeDAO = employeeDAO;
    }

    public int getTotalEmployeeCount() {
        return employeeDAO.getTotalEmployeeCount();
    }

    public BigDecimal getAverageSalary() {
        return employeeDAO.getAverageSalary();
    }

    public Optional<Employee> getHighestPaidEmployee() {
        return employeeDAO.getHighestPaidEmployee();
    }

    public Optional<Employee> getLowestPaidEmployee() {
        return employeeDAO.getLowestPaidEmployee();
    }

    public Map<String, Integer> getDepartmentWiseEmployeeCount() {
        return employeeDAO.getDepartmentWiseEmployeeCount();
    }

    public Map<String, BigDecimal> getDepartmentWiseAverageSalary() {
        return employeeDAO.getDepartmentWiseAverageSalary();
    }
}
