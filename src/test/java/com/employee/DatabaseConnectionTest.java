package com.employee;

import com.employee.database.DatabaseConnection;
import com.employee.exception.DatabaseException;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies PostgreSQL connectivity, table existence, and graceful error handling.
 */
class DatabaseConnectionTest {

    @Test
    void testConnectionAndTablesExist() throws SQLException {
        boolean configured = DatabaseConnectionTest.class
                .getClassLoader()
                .getResource("db.properties") != null;
        Assumptions.assumeTrue(configured,
                "Skipping live DB test: src/main/resources/db.properties not configured yet.");

        try (Connection conn = DatabaseConnection.getConnection()) {
            assertNotNull(conn, "Connection should not be null");
            assertFalse(conn.isClosed(), "Connection should be open");

            // 1. Execute a simple SELECT query
            try (PreparedStatement ps = conn.prepareStatement("SELECT 1");
                 ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "SELECT 1 should return a row");
                assertEquals(1, rs.getInt(1));
            }

            // 2. Verify that both 'departments' and 'employees' tables exist
            String tableQuery = """
                    SELECT table_name
                    FROM information_schema.tables
                    WHERE table_schema = 'public'
                      AND table_name IN ('departments', 'employees')
                    """;
            Set<String> foundTables = new HashSet<>();
            try (PreparedStatement ps = conn.prepareStatement(tableQuery);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    foundTables.add(rs.getString("table_name"));
                }
            }

            assertTrue(foundTables.contains("departments"), "Table 'departments' should exist");
            assertTrue(foundTables.contains("employees"), "Table 'employees' should exist");
        }
    }

    @Test
    void testInvalidCredentialsThrowsDatabaseException() {
        DatabaseException ex = assertThrows(DatabaseException.class, () ->
                DatabaseConnection.getConnection(
                        "jdbc:postgresql://localhost:5432/employee_management",
                        "invalid_user",
                        "wrong_password"
                )
        );
        assertTrue(ex.getMessage().contains("Failed to connect to PostgreSQL database"));
    }

    @Test
    void testUnavailableDatabaseThrowsDatabaseException() {
        DatabaseException ex = assertThrows(DatabaseException.class, () ->
                DatabaseConnection.getConnection(
                        "jdbc:postgresql://localhost:59999/nonexistent_db",
                        "postgres",
                        "postgres"
                )
        );
        assertTrue(ex.getMessage().contains("Failed to connect to PostgreSQL database"));
    }
}
