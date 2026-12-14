package com.employee.dao;

import com.employee.database.DatabaseConnection;
import com.employee.exception.DatabaseException;
import com.employee.model.Employee;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Data Access Object for CRUD and query operations on the 'employees' table.
 */
public class EmployeeDAO {

    private static final String BASE_SELECT =
            "SELECT employee_id, first_name, last_name, email, salary, hire_date, department_id FROM employees";

    private static final String INSERT_SQL =
            "INSERT INTO employees (first_name, last_name, email, salary, hire_date, department_id) "
            + "VALUES (?, ?, ?, ?, ?, ?) RETURNING employee_id";
    private static final String SELECT_ALL_SQL = BASE_SELECT + " ORDER BY employee_id";
    private static final String SELECT_BY_ID_SQL = BASE_SELECT + " WHERE employee_id = ?";
    private static final String SEARCH_BY_NAME_SQL =
            BASE_SELECT + " WHERE first_name ILIKE ? OR last_name ILIKE ? "
            + "OR (first_name || ' ' || last_name) ILIKE ? ORDER BY employee_id";
    private static final String UPDATE_SQL =
            "UPDATE employees SET first_name = ?, last_name = ?, email = ?, salary = ?, hire_date = ?, department_id = ? "
            + "WHERE employee_id = ?";
    private static final String UPDATE_SALARY_SQL =
            "UPDATE employees SET salary = ? WHERE employee_id = ?";
    private static final String DELETE_SQL =
            "DELETE FROM employees WHERE employee_id = ?";
    private static final String SELECT_BY_DEPARTMENT_SQL =
            BASE_SELECT + " WHERE department_id = ? ORDER BY employee_id";
    private static final String SELECT_BY_SALARY_RANGE_SQL =
            BASE_SELECT + " WHERE salary BETWEEN ? AND ? ORDER BY salary DESC, employee_id";
    private static final String COUNT_ALL_SQL =
            "SELECT COUNT(*) FROM employees";
    private static final String AVG_SALARY_SQL =
            "SELECT COALESCE(AVG(salary), 0) FROM employees";
    private static final String HIGHEST_PAID_SQL =
            BASE_SELECT + " ORDER BY salary DESC, employee_id ASC LIMIT 1";
    private static final String LOWEST_PAID_SQL =
            BASE_SELECT + " ORDER BY salary ASC, employee_id ASC LIMIT 1";
    private static final String DEPT_WISE_COUNT_SQL =
            "SELECT d.department_name, COUNT(e.employee_id) AS emp_count "
            + "FROM departments d LEFT JOIN employees e ON d.department_id = e.department_id "
            + "GROUP BY d.department_id, d.department_name ORDER BY d.department_name";
    private static final String DEPT_WISE_AVG_SALARY_SQL =
            "SELECT d.department_name, COALESCE(AVG(e.salary), 0) AS avg_salary "
            + "FROM departments d LEFT JOIN employees e ON d.department_id = e.department_id "
            + "GROUP BY d.department_id, d.department_name ORDER BY d.department_name";

    /**
     * Inserts a new employee and populates its generated employeeId.
     */
    public Employee addEmployee(Employee employee) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL)) {

            ps.setString(1, employee.getFirstName());
            ps.setString(2, employee.getLastName());
            ps.setString(3, employee.getEmail());
            ps.setBigDecimal(4, employee.getSalary());
            ps.setDate(5, toSqlDate(employee.getHireDate()));
            ps.setInt(6, employee.getDepartmentId());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    employee.setEmployeeId(rs.getInt("employee_id"));
                } else {
                    throw new DatabaseException("Inserting employee failed: no ID returned.");
                }
            }
            return employee;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to add employee: " + e.getMessage(), e);
        }
    }

    /**
     * Returns all employees ordered by employee_id.
     */
    public List<Employee> getAllEmployees() {
        List<Employee> employees = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                employees.add(mapRowToEmployee(rs));
            }
            return employees;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve employees: " + e.getMessage(), e);
        }
    }

    /**
     * Finds an employee by ID.
     */
    public Optional<Employee> getEmployeeById(int employeeId) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID_SQL)) {

            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToEmployee(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find employee by ID " + employeeId + ": " + e.getMessage(), e);
        }
    }

    /**
     * Searches employees whose first name, last name, or full name matches the given pattern.
     */
    public List<Employee> searchEmployeesByName(String name) {
        List<Employee> employees = new ArrayList<>();
        String pattern = "%" + name + "%";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SEARCH_BY_NAME_SQL)) {

            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    employees.add(mapRowToEmployee(rs));
                }
            }
            return employees;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to search employees by name '" + name + "': " + e.getMessage(), e);
        }
    }

    /**
     * Updates all editable fields of an existing employee.
     *
     * @return true if a row was updated, false if no employee matched the ID
     */
    public boolean updateEmployee(Employee employee) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_SQL)) {

            ps.setString(1, employee.getFirstName());
            ps.setString(2, employee.getLastName());
            ps.setString(3, employee.getEmail());
            ps.setBigDecimal(4, employee.getSalary());
            ps.setDate(5, toSqlDate(employee.getHireDate()));
            ps.setInt(6, employee.getDepartmentId());
            ps.setInt(7, employee.getEmployeeId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update employee ID " + employee.getEmployeeId() + ": " + e.getMessage(), e);
        }
    }

    /**
     * Updates only the salary of an existing employee.
     *
     * @return true if a row was updated, false if no employee matched the ID
     */
    public boolean updateEmployeeSalary(int employeeId, BigDecimal salary) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_SALARY_SQL)) {

            ps.setBigDecimal(1, salary);
            ps.setInt(2, employeeId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update salary for employee ID " + employeeId + ": " + e.getMessage(), e);
        }
    }

    /**
     * Deletes an employee by ID.
     *
     * @return true if a row was deleted, false if no employee matched the ID
     */
    public boolean deleteEmployee(int employeeId) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_SQL)) {

            ps.setInt(1, employeeId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete employee ID " + employeeId + ": " + e.getMessage(), e);
        }
    }

    /**
     * Returns all employees belonging to a specific department.
     */
    public List<Employee> getEmployeesByDepartment(int departmentId) {
        List<Employee> employees = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_DEPARTMENT_SQL)) {

            ps.setInt(1, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    employees.add(mapRowToEmployee(rs));
                }
            }
            return employees;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve employees for department ID " + departmentId + ": " + e.getMessage(), e);
        }
    }

    /**
     * Returns all employees whose salary falls within [min, max] inclusive.
     */
    public List<Employee> getEmployeesBySalaryRange(BigDecimal min, BigDecimal max) {
        List<Employee> employees = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_SALARY_RANGE_SQL)) {

            ps.setBigDecimal(1, min);
            ps.setBigDecimal(2, max);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    employees.add(mapRowToEmployee(rs));
                }
            }
            return employees;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve employees in salary range: " + e.getMessage(), e);
        }
    }

    /**
     * Returns the total number of employees.
     */
    public int getTotalEmployeeCount() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count employees: " + e.getMessage(), e);
        }
    }

    /**
     * Returns the average salary across all employees, scaled to 2 decimal places.
     */
    public BigDecimal getAverageSalary() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(AVG_SALARY_SQL);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                BigDecimal avg = rs.getBigDecimal(1);
                return avg != null ? avg.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            }
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to calculate average salary: " + e.getMessage(), e);
        }
    }

    /**
     * Returns the highest-paid employee, if any exist.
     */
    public Optional<Employee> getHighestPaidEmployee() {
        return fetchSingleEmployee(HIGHEST_PAID_SQL, "Failed to find highest-paid employee");
    }

    /**
     * Returns the lowest-paid employee, if any exist.
     */
    public Optional<Employee> getLowestPaidEmployee() {
        return fetchSingleEmployee(LOWEST_PAID_SQL, "Failed to find lowest-paid employee");
    }

    /**
     * Returns a map of department name to employee count.
     */
    public Map<String, Integer> getDepartmentWiseEmployeeCount() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(DEPT_WISE_COUNT_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                counts.put(rs.getString("department_name"), rs.getInt("emp_count"));
            }
            return counts;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve department-wise employee count: " + e.getMessage(), e);
        }
    }

    /**
     * Returns a map of department name to average salary, scaled to 2 decimal places.
     */
    public Map<String, BigDecimal> getDepartmentWiseAverageSalary() {
        Map<String, BigDecimal> averages = new LinkedHashMap<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(DEPT_WISE_AVG_SALARY_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                BigDecimal avg = rs.getBigDecimal("avg_salary");
                averages.put(
                        rs.getString("department_name"),
                        avg != null ? avg.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                );
            }
            return averages;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve department-wise average salary: " + e.getMessage(), e);
        }
    }

    private Optional<Employee> fetchSingleEmployee(String sql, String errorMessage) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return Optional.of(mapRowToEmployee(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException(errorMessage + ": " + e.getMessage(), e);
        }
    }

    private Employee mapRowToEmployee(ResultSet rs) throws SQLException {
        Date sqlDate = rs.getDate("hire_date");
        LocalDate hireDate = sqlDate != null ? sqlDate.toLocalDate() : null;

        return new Employee(
                rs.getInt("employee_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email"),
                rs.getBigDecimal("salary"),
                hireDate,
                rs.getInt("department_id")
        );
    }

    private Date toSqlDate(LocalDate localDate) {
        return localDate != null ? Date.valueOf(localDate) : null;
    }
}
