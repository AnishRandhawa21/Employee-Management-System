package com.employee.dao;

import com.employee.database.DatabaseConnection;
import com.employee.exception.DatabaseException;
import com.employee.model.Department;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for CRUD operations on the 'departments' table.
 */
public class DepartmentDAO {

    private static final String INSERT_SQL =
            "INSERT INTO departments (department_name, location) VALUES (?, ?) RETURNING department_id";
    private static final String SELECT_ALL_SQL =
            "SELECT department_id, department_name, location FROM departments ORDER BY department_id";
    private static final String SELECT_BY_ID_SQL =
            "SELECT department_id, department_name, location FROM departments WHERE department_id = ?";
    private static final String UPDATE_SQL =
            "UPDATE departments SET department_name = ?, location = ? WHERE department_id = ?";
    private static final String DELETE_SQL =
            "DELETE FROM departments WHERE department_id = ?";
    private static final String COUNT_EMPLOYEES_SQL =
            "SELECT COUNT(*) FROM employees WHERE department_id = ?";

    /**
     * Inserts a new department and populates its generated departmentId.
     */
    public Department addDepartment(Department department) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL)) {

            ps.setString(1, department.getDepartmentName());
            ps.setString(2, department.getLocation());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    department.setDepartmentId(rs.getInt("department_id"));
                } else {
                    throw new DatabaseException("Inserting department failed: no ID returned.");
                }
            }
            return department;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to add department: " + e.getMessage(), e);
        }
    }

    /**
     * Returns all departments ordered by department_id.
     */
    public List<Department> getAllDepartments() {
        List<Department> departments = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                departments.add(mapRowToDepartment(rs));
            }
            return departments;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve departments: " + e.getMessage(), e);
        }
    }

    /**
     * Finds a department by its ID.
     */
    public Optional<Department> getDepartmentById(int departmentId) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID_SQL)) {

            ps.setInt(1, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToDepartment(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find department by ID " + departmentId + ": " + e.getMessage(), e);
        }
    }

    /**
     * Updates an existing department's name and location.
     *
     * @return true if a row was updated, false if no department matched the ID
     */
    public boolean updateDepartment(Department department) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_SQL)) {

            ps.setString(1, department.getDepartmentName());
            ps.setString(2, department.getLocation());
            ps.setInt(3, department.getDepartmentId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update department ID " + department.getDepartmentId() + ": " + e.getMessage(), e);
        }
    }

    /**
     * Deletes a department by ID.
     *
     * @return true if a row was deleted, false if no department matched the ID
     */
    public boolean deleteDepartment(int departmentId) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_SQL)) {

            ps.setInt(1, departmentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete department ID " + departmentId + ": " + e.getMessage(), e);
        }
    }

    /**
     * Counts how many employees are currently assigned to the given department.
     */
    public int getEmployeeCountByDepartment(int departmentId) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_EMPLOYEES_SQL)) {

            ps.setInt(1, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                return 0;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count employees for department ID " + departmentId + ": " + e.getMessage(), e);
        }
    }

    private Department mapRowToDepartment(ResultSet rs) throws SQLException {
        return new Department(
                rs.getInt("department_id"),
                rs.getString("department_name"),
                rs.getString("location")
        );
    }
}
