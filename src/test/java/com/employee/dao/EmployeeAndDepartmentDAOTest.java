package com.employee.dao;

import com.employee.database.DatabaseConnection;
import com.employee.exception.DatabaseException;
import com.employee.model.Department;
import com.employee.model.Employee;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for DepartmentDAO and EmployeeDAO against PostgreSQL.
 * Skipped automatically if db.properties is not configured or PostgreSQL is unreachable.
 */
class EmployeeAndDepartmentDAOTest {

    private DepartmentDAO departmentDAO;
    private EmployeeDAO employeeDAO;
    private final List<Integer> createdEmployeeIds = new ArrayList<>();
    private final List<Integer> createdDepartmentIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        Assumptions.assumeTrue(isDatabaseAvailable(),
                "Skipping DAO integration tests: PostgreSQL is not configured or unreachable.");
        departmentDAO = new DepartmentDAO();
        employeeDAO = new EmployeeDAO();
    }

    @AfterEach
    void tearDown() {
        for (Integer empId : createdEmployeeIds) {
            try {
                employeeDAO.deleteEmployee(empId);
            } catch (DatabaseException ignored) {
            }
        }
        for (Integer deptId : createdDepartmentIds) {
            try {
                departmentDAO.deleteDepartment(deptId);
            } catch (DatabaseException ignored) {
            }
        }
        createdEmployeeIds.clear();
        createdDepartmentIds.clear();
    }

    @Test
    void testDepartmentInsertionAndRetrieval() {
        Department dept = createTestDepartment("QA-" + uniqueSuffix(), "Chennai");
        assertTrue(dept.getDepartmentId() > 0, "Generated departmentId should be positive");

        Optional<Department> fetched = departmentDAO.getDepartmentById(dept.getDepartmentId());
        assertTrue(fetched.isPresent());
        assertEquals(dept.getDepartmentName(), fetched.get().getDepartmentName());
        assertEquals("Chennai", fetched.get().getLocation());
    }

    @Test
    void testEmployeeInsertionGeneratedIdAndRetrieval() {
        Department dept = createTestDepartment("Dept-" + uniqueSuffix(), "Bengaluru");
        Employee emp = createTestEmployee("Test", "User", "test." + uniqueSuffix() + "@company.com",
                new BigDecimal("70000.00"), dept.getDepartmentId());

        assertTrue(emp.getEmployeeId() > 0, "Generated employeeId should be positive");

        Optional<Employee> byId = employeeDAO.getEmployeeById(emp.getEmployeeId());
        assertTrue(byId.isPresent());
        assertEquals(emp.getEmail(), byId.get().getEmail());

        List<Employee> all = employeeDAO.getAllEmployees();
        assertTrue(all.stream().anyMatch(e -> e.getEmployeeId() == emp.getEmployeeId()));
    }

    @Test
    void testUpdateEmployeeDetailsAndDelete() {
        Department dept = createTestDepartment("Dept-" + uniqueSuffix(), "Pune");
        Employee emp = createTestEmployee("Old", "Name", "upd." + uniqueSuffix() + "@company.com",
                new BigDecimal("50000.00"), dept.getDepartmentId());

        emp.setFirstName("Updated");
        emp.setSalary(new BigDecimal("65000.00"));
        assertTrue(employeeDAO.updateEmployee(emp));

        Employee updated = employeeDAO.getEmployeeById(emp.getEmployeeId()).orElseThrow();
        assertEquals("Updated", updated.getFirstName());
        assertEquals(0, new BigDecimal("65000.00").compareTo(updated.getSalary()));

        assertTrue(employeeDAO.deleteEmployee(emp.getEmployeeId()));
        assertTrue(employeeDAO.getEmployeeById(emp.getEmployeeId()).isEmpty());
        assertFalse(employeeDAO.deleteEmployee(emp.getEmployeeId()), "Deleting again should return false");
    }

    @Test
    void testDuplicateEmailThrowsDatabaseException() {
        Department dept = createTestDepartment("Dept-" + uniqueSuffix(), "Mumbai");
        String duplicateEmail = "dup." + uniqueSuffix() + "@company.com";
        createTestEmployee("First", "User", duplicateEmail, new BigDecimal("55000.00"), dept.getDepartmentId());

        Employee duplicate = new Employee("Second", "User", duplicateEmail,
                new BigDecimal("60000.00"), LocalDate.now(), dept.getDepartmentId());

        assertThrows(DatabaseException.class, () -> employeeDAO.addEmployee(duplicate));
    }

    @Test
    void testDeleteDepartmentWithAssignedEmployeesFails() {
        Department dept = createTestDepartment("Dept-" + uniqueSuffix(), "Delhi");
        createTestEmployee("Assigned", "Emp", "assigned." + uniqueSuffix() + "@company.com",
                new BigDecimal("50000.00"), dept.getDepartmentId());

        assertEquals(1, departmentDAO.getEmployeeCountByDepartment(dept.getDepartmentId()));
        assertThrows(DatabaseException.class, () -> departmentDAO.deleteDepartment(dept.getDepartmentId()));
    }

    private Department createTestDepartment(String name, String location) {
        Department saved = departmentDAO.addDepartment(new Department(name, location));
        createdDepartmentIds.add(saved.getDepartmentId());
        return saved;
    }

    private Employee createTestEmployee(String first, String last, String email, BigDecimal salary, int deptId) {
        Employee saved = employeeDAO.addEmployee(
                new Employee(first, last, email, salary, LocalDate.of(2024, 1, 15), deptId));
        createdEmployeeIds.add(saved.getEmployeeId());
        return saved;
    }

    private String uniqueSuffix() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    private boolean isDatabaseAvailable() {
        if (getClass().getClassLoader().getResource("db.properties") == null) {
            return false;
        }
        try (Connection ignored = DatabaseConnection.getConnection()) {
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
