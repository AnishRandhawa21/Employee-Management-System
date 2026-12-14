package com.employee;

import com.employee.service.DepartmentService;
import com.employee.service.EmployeeService;
import com.employee.service.ReportService;
import com.employee.util.ConsoleMenu;

import java.util.Scanner;

/**
 * Minimal entry point that wires services into the ConsoleMenu and starts the application.
 */
public class Main {

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            EmployeeService employeeService = new EmployeeService();
            DepartmentService departmentService = new DepartmentService();
            ReportService reportService = new ReportService();

            ConsoleMenu menu = new ConsoleMenu(scanner, employeeService, departmentService, reportService);
            menu.start();
        }
    }
}
