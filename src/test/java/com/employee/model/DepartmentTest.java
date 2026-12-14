package com.employee.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DepartmentTest {

    @Test
    void testDefaultConstructorAndSettersGetters() {
        Department dept = new Department();
        dept.setDepartmentId(3);
        dept.setDepartmentName("Engineering");
        dept.setLocation("Bengaluru");

        assertEquals(3, dept.getDepartmentId());
        assertEquals("Engineering", dept.getDepartmentName());
        assertEquals("Bengaluru", dept.getLocation());
    }

    @Test
    void testParameterizedConstructors() {
        Department unsaved = new Department("Finance", "Pune");
        assertEquals(0, unsaved.getDepartmentId());
        assertEquals("Finance", unsaved.getDepartmentName());
        assertEquals("Pune", unsaved.getLocation());

        Department saved = new Department(4, "Finance", "Pune");
        assertEquals(4, saved.getDepartmentId());
    }

    @Test
    void testEqualsAndHashCode() {
        Department d1 = new Department(1, "Engineering", "Bengaluru");
        Department d2 = new Department(1, "Eng", "Mumbai");
        Department d3 = new Department(2, "Engineering", "Bengaluru");

        assertEquals(d1, d2);
        assertEquals(d1.hashCode(), d2.hashCode());
        assertNotEquals(d1, d3);
        assertNotEquals(d1, null);

        Department unsaved1 = new Department("HR", "Mumbai");
        Department unsaved2 = new Department("HR", "Mumbai");
        assertEquals(unsaved1, unsaved1);
        assertNotEquals(unsaved1, unsaved2);
    }

    @Test
    void testToStringContainsKeyFields() {
        Department dept = new Department(2, "Marketing", "Hyderabad");
        String str = dept.toString();
        assertTrue(str.contains("departmentId=2"));
        assertTrue(str.contains("Marketing"));
        assertTrue(str.contains("Hyderabad"));
    }
}
