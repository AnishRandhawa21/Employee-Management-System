package com.employee.model;

import java.util.Objects;

/**
 * Represents a department within the organization.
 * Pure POJO independent of JDBC and business validation.
 */
public class Department {

    private int departmentId;
    private String departmentName;
    private String location;

    public Department() {
    }

    /**
     * Constructor for creating a new department before an ID is assigned by the database.
     */
    public Department(String departmentName, String location) {
        this.departmentName = departmentName;
        this.location = location;
    }

    /**
     * Full constructor for reconstructing an existing department from the database.
     */
    public Department(int departmentId, String departmentName, String location) {
        this.departmentId = departmentId;
        this.departmentName = departmentName;
        this.location = location;
    }

    public int getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(int departmentId) {
        this.departmentId = departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    @Override
    public String toString() {
        return "Department{" +
                "departmentId=" + departmentId +
                ", departmentName='" + departmentName + '\'' +
                ", location='" + location + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Department other = (Department) o;
        if (this.departmentId <= 0 || other.departmentId <= 0) {
            return false;
        }
        return this.departmentId == other.departmentId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(departmentId);
    }
}
