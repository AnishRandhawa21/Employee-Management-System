package com.employee.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeTest {

    @Test
    void testDefaultConstructorAndSettersGetters() {
        Employee emp = new Employee();
        LocalDate hireDate = LocalDate.of(2024, 6, 15);
        BigDecimal salary = new BigDecimal("75000.50");

        emp.setEmployeeId(10);
        emp.setFirstName("Aarav");
        emp.setLastName("Sharma");
        emp.setEmail("aarav.sharma@company.com");
        emp.setSalary(salary);
        emp.setHireDate(hireDate);
        emp.setDepartmentId(2);

        assertEquals(10, emp.getEmployeeId());
        assertEquals("Aarav", emp.getFirstName());
        assertEquals("Sharma", emp.getLastName());
        assertEquals("aarav.sharma@company.com", emp.getEmail());
        assertEquals(salary, emp.getSalary());
        assertEquals(hireDate, emp.getHireDate());
        assertEquals(2, emp.getDepartmentId());
    }

    @Test
    void testParameterizedConstructors() {
        LocalDate hireDate = LocalDate.of(2023, 3, 1);
        BigDecimal salary = new BigDecimal("85000.00");

        Employee unsaved = new Employee("Priya", "Nair", "priya@company.com", salary, hireDate, 1);
        assertEquals(0, unsaved.getEmployeeId());
        assertEquals("Priya", unsaved.getFirstName());
        assertEquals(1, unsaved.getDepartmentId());

        Employee saved = new Employee(5, "Priya", "Nair", "priya@company.com", salary, hireDate, 1);
        assertEquals(5, saved.getEmployeeId());
        assertEquals("Nair", saved.getLastName());
    }

    @Test
    void testEqualsAndHashCode() {
        Employee e1 = new Employee(1, "A", "B", "a@b.com", BigDecimal.TEN, LocalDate.now(), 1);
        Employee e2 = new Employee(1, "X", "Y", "x@y.com", BigDecimal.ONE, LocalDate.now(), 2);
        Employee e3 = new Employee(2, "A", "B", "a@b.com", BigDecimal.TEN, LocalDate.now(), 1);

        // Same ID -> equal and same hashCode
        assertEquals(e1, e2);
        assertEquals(e1.hashCode(), e2.hashCode());

        // Different ID -> not equal
        assertNotEquals(e1, e3);
        assertNotEquals(e1, null);
        assertNotEquals(e1, "not an employee");

        // Unsaved employees (ID == 0) should only equal themselves
        Employee unsaved1 = new Employee("A", "B", "a@b.com", BigDecimal.TEN, LocalDate.now(), 1);
        Employee unsaved2 = new Employee("A", "B", "a@b.com", BigDecimal.TEN, LocalDate.now(), 1);
        assertEquals(unsaved1, unsaved1);
        assertNotEquals(unsaved1, unsaved2);
    }

    @Test
    void testToStringContainsKeyFields() {
        Employee emp = new Employee(7, "Rohan", "Verma", "rohan@company.com",
                new BigDecimal("60000.00"), LocalDate.of(2024, 1, 10), 3);
        String str = emp.toString();
        assertTrue(str.contains("employeeId=7"));
        assertTrue(str.contains("Rohan"));
        assertTrue(str.contains("rohan@company.com"));
    }
}
