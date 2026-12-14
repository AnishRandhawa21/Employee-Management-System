package com.employee.exception;

/**
 * Custom unchecked exception thrown when an employee record cannot be found by ID.
 */
public class EmployeeNotFoundException extends RuntimeException {

    public EmployeeNotFoundException(int employeeId) {
        super("Employee with ID " + employeeId + " was not found.");
    }

    public EmployeeNotFoundException(String message) {
        super(message);
    }
}
