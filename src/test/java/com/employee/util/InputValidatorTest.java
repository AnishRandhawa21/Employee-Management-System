package com.employee.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class InputValidatorTest {

    @Test
    void testRequireNonBlank() {
        assertEquals("Aarav", InputValidator.requireNonBlank("  Aarav  ", "First name"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.requireNonBlank(null, "First name"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.requireNonBlank("   ", "First name"));
    }

    @Test
    void testValidateEmail() {
        assertEquals("user@company.com", InputValidator.validateEmail(" user@company.com "));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validateEmail("invalid-email"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validateEmail("user@"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validateEmail(""));
    }

    @Test
    void testValidateSalary() {
        assertEquals(BigDecimal.ZERO, InputValidator.validateSalary(BigDecimal.ZERO));
        assertEquals(new BigDecimal("50000.00"), InputValidator.validateSalary(new BigDecimal("50000.00")));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validateSalary(null));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validateSalary(new BigDecimal("-1.00")));
    }

    @Test
    void testValidateSalaryRange() {
        assertDoesNotThrow(() -> InputValidator.validateSalaryRange(
                new BigDecimal("30000"), new BigDecimal("80000")));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validateSalaryRange(
                new BigDecimal("90000"), new BigDecimal("50000")));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validateSalaryRange(
                new BigDecimal("-100"), new BigDecimal("50000")));
    }

    @Test
    void testValidateIdsAndHireDate() {
        assertEquals(1, InputValidator.validateEmployeeId(1));
        assertEquals(2, InputValidator.validateDepartmentId(2));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validateEmployeeId(0));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validateDepartmentId(-5));

        LocalDate today = LocalDate.now();
        assertEquals(today, InputValidator.validateHireDate(today));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.validateHireDate(null));
    }
}
