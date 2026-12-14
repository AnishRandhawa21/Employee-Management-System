package com.employee.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Centralized input validation helpers used by the service layer
 * before executing database operations.
 */
public final class InputValidator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private InputValidator() {
        // Prevent instantiation of utility class
    }

    /**
     * Ensures a string is not null or blank and returns the trimmed value.
     */
    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be empty.");
        }
        return value.trim();
    }

    /**
     * Ensures an email is non-blank and matches a valid email format.
     */
    public static String validateEmail(String email) {
        String trimmed = requireNonBlank(email, "Email");
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("Invalid email format: '" + trimmed + "'.");
        }
        return trimmed;
    }

    /**
     * Ensures a salary is non-null and greater than or equal to zero.
     */
    public static BigDecimal validateSalary(BigDecimal salary) {
        if (salary == null) {
            throw new IllegalArgumentException("Salary must not be null.");
        }
        if (salary.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Salary must not be negative.");
        }
        return salary;
    }

    /**
     * Ensures a positive employee ID.
     */
    public static int validateEmployeeId(int employeeId) {
        return validatePositiveId(employeeId, "Employee ID");
    }

    /**
     * Ensures a positive department ID.
     */
    public static int validateDepartmentId(int departmentId) {
        return validatePositiveId(departmentId, "Department ID");
    }

    /**
     * Ensures both bounds are non-negative and min <= max.
     */
    public static void validateSalaryRange(BigDecimal min, BigDecimal max) {
        validateSalary(min);
        validateSalary(max);
        if (min.compareTo(max) > 0) {
            throw new IllegalArgumentException(
                    "Minimum salary (" + min + ") cannot be greater than maximum salary (" + max + ").");
        }
    }

    /**
     * Ensures a hire date is provided.
     */
    public static LocalDate validateHireDate(LocalDate hireDate) {
        if (hireDate == null) {
            throw new IllegalArgumentException("Hire date must not be null.");
        }
        return hireDate;
    }

    private static int validatePositiveId(int id, String fieldName) {
        if (id <= 0) {
            throw new IllegalArgumentException(fieldName + " must be a positive integer.");
        }
        return id;
    }
}
