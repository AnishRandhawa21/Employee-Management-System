package com.employee.service;

import com.employee.dao.DepartmentDAO;
import com.employee.dao.EmployeeDAO;
import com.employee.exception.EmployeeNotFoundException;
import com.employee.model.Department;
import com.employee.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pure unit tests for EmployeeService and DepartmentService using in-memory DAO stubs.
 */
class ServiceLayerTest {

    private StubEmployeeDAO stubEmployeeDAO;
    private StubDepartmentDAO stubDepartmentDAO;
    private EmployeeService employeeService;
    private DepartmentService departmentService;

    @BeforeEach
    void setUp() {
        stubEmployeeDAO = new StubEmployeeDAO();
        stubDepartmentDAO = new StubDepartmentDAO();
        employeeService = new EmployeeService(stubEmployeeDAO, stubDepartmentDAO);
        departmentService = new DepartmentService(stubDepartmentDAO);

        stubDepartmentDAO.seed(new Department(1, "Engineering", "Bengaluru"));
    }

    @Test
    void testEmptyEmployeeNameThrowsIllegalArgumentException() {
        Employee emp = new Employee("  ", "Sharma", "aarav@company.com",
                new BigDecimal("50000"), LocalDate.now(), 1);
        assertThrows(IllegalArgumentException.class, () -> employeeService.addEmployee(emp));
    }

    @Test
    void testInvalidEmailThrowsIllegalArgumentException() {
        Employee emp = new Employee("Aarav", "Sharma", "not-an-email",
                new BigDecimal("50000"), LocalDate.now(), 1);
        assertThrows(IllegalArgumentException.class, () -> employeeService.addEmployee(emp));
    }

    @Test
    void testNegativeSalaryThrowsIllegalArgumentException() {
        Employee emp = new Employee("Aarav", "Sharma", "aarav@company.com",
                new BigDecimal("-500.00"), LocalDate.now(), 1);
        assertThrows(IllegalArgumentException.class, () -> employeeService.addEmployee(emp));
    }

    @Test
    void testInvalidSalaryRangeThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () ->
                employeeService.getEmployeesBySalaryRange(new BigDecimal("90000"), new BigDecimal("50000")));
    }

    @Test
    void testEmployeeNotFoundThrowsEmployeeNotFoundException() {
        assertThrows(EmployeeNotFoundException.class, () -> employeeService.getEmployeeById(999));
        assertThrows(EmployeeNotFoundException.class, () ->
                employeeService.updateEmployeeSalary(999, new BigDecimal("60000")));
        assertThrows(EmployeeNotFoundException.class, () -> employeeService.deleteEmployee(999));
    }

    @Test
    void testDepartmentNotFoundThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> departmentService.getDepartmentById(999));
        assertThrows(IllegalArgumentException.class, () -> departmentService.deleteDepartment(999));
    }

    @Test
    void testDeleteDepartmentWithAssignedEmployeesIsPrevented() {
        stubDepartmentDAO.setAssignedEmployeeCount(1, 3);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                departmentService.deleteDepartment(1));
        assertTrue(ex.getMessage().contains("3 employee(s)"));
        assertFalse(stubDepartmentDAO.deleteCalled);
    }

    // --- Lightweight in-memory DAO stubs for isolated unit testing ---

    private static class StubDepartmentDAO extends DepartmentDAO {
        private final Map<Integer, Department> store = new HashMap<>();
        private final Map<Integer, Integer> employeeCounts = new HashMap<>();
        boolean deleteCalled = false;

        void seed(Department dept) {
            store.put(dept.getDepartmentId(), dept);
        }

        void setAssignedEmployeeCount(int deptId, int count) {
            employeeCounts.put(deptId, count);
        }

        @Override
        public Optional<Department> getDepartmentById(int departmentId) {
            return Optional.ofNullable(store.get(departmentId));
        }

        @Override
        public int getEmployeeCountByDepartment(int departmentId) {
            return employeeCounts.getOrDefault(departmentId, 0);
        }

        @Override
        public boolean deleteDepartment(int departmentId) {
            deleteCalled = true;
            return store.remove(departmentId) != null;
        }
    }

    private static class StubEmployeeDAO extends EmployeeDAO {
        private final Map<Integer, Employee> store = new HashMap<>();

        @Override
        public Optional<Employee> getEmployeeById(int employeeId) {
            return Optional.ofNullable(store.get(employeeId));
        }

        @Override
        public boolean updateEmployeeSalary(int employeeId, BigDecimal salary) {
            return false;
        }

        @Override
        public boolean deleteEmployee(int employeeId) {
            return store.remove(employeeId) != null;
        }
    }
}
