package com.employee.util;

import com.employee.exception.DatabaseException;
import com.employee.exception.EmployeeNotFoundException;
import com.employee.model.Department;
import com.employee.model.Employee;
import com.employee.service.DepartmentService;
import com.employee.service.EmployeeService;
import com.employee.service.ReportService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

/**
 * Menu-driven console interface for the Employee Management System.
 * Communicates exclusively with the service layer.
 */
public class ConsoleMenu {

    private final Scanner scanner;
    private final EmployeeService employeeService;
    private final DepartmentService departmentService;
    private final ReportService reportService;

    public ConsoleMenu(Scanner scanner,
                       EmployeeService employeeService,
                       DepartmentService departmentService,
                       ReportService reportService) {
        this.scanner = scanner;
        this.employeeService = employeeService;
        this.departmentService = departmentService;
        this.reportService = reportService;
    }

    /**
     * Starts the main interactive menu loop.
     */
    public void start() {
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Select an option: ");
            switch (choice) {
                case 1 -> handleEmployeeMenu();
                case 2 -> handleDepartmentMenu();
                case 3 -> handleReportsMenu();
                case 4 -> {
                    System.out.println("Exiting Employee Management System. Goodbye!");
                    running = false;
                }
                default -> System.out.println("[Error] Invalid option. Please choose 1-4.");
            }
        }
    }

    private void printMainMenu() {
        System.out.println();
        System.out.println("====================================");
        System.out.println("       EMPLOYEE MANAGEMENT SYSTEM");
        System.out.println("====================================");
        System.out.println("1. Employee Management");
        System.out.println("2. Department Management");
        System.out.println("3. Reports and Analytics");
        System.out.println("4. Exit");
        System.out.println();
    }

    // ==================== EMPLOYEE MENU ====================

    private void handleEmployeeMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Employee Management ---");
            System.out.println("1. Add Employee");
            System.out.println("2. View All Employees");
            System.out.println("3. Search Employee by ID");
            System.out.println("4. Search Employees by Name");
            System.out.println("5. Update Employee Details");
            System.out.println("6. Update Employee Salary");
            System.out.println("7. Delete Employee");
            System.out.println("8. Filter Employees by Department");
            System.out.println("9. Filter Employees by Salary Range");
            System.out.println("0. Back to Main Menu");

            int choice = readInt("Select an option: ");
            switch (choice) {
                case 1 -> executeSafely(this::addEmployee);
                case 2 -> executeSafely(this::viewAllEmployees);
                case 3 -> executeSafely(this::searchEmployeeById);
                case 4 -> executeSafely(this::searchEmployeesByName);
                case 5 -> executeSafely(this::updateEmployee);
                case 6 -> executeSafely(this::updateEmployeeSalary);
                case 7 -> executeSafely(this::deleteEmployee);
                case 8 -> executeSafely(this::filterEmployeesByDepartment);
                case 9 -> executeSafely(this::filterEmployeesBySalaryRange);
                case 0 -> back = true;
                default -> System.out.println("[Error] Invalid option. Please choose 0-9.");
            }
        }
    }

    private void addEmployee() {
        String firstName = readString("First Name: ");
        String lastName = readString("Last Name: ");
        String email = readString("Email: ");
        BigDecimal salary = readBigDecimal("Salary: ");
        LocalDate hireDate = readDate("Hire Date (YYYY-MM-DD): ");
        int departmentId = readInt("Department ID: ");

        Employee employee = new Employee(firstName, lastName, email, salary, hireDate, departmentId);
        Employee saved = employeeService.addEmployee(employee);
        System.out.println("[Success] Employee added with ID: " + saved.getEmployeeId());
    }

    private void viewAllEmployees() {
        printEmployeeList(employeeService.getAllEmployees());
    }

    private void searchEmployeeById() {
        int id = readInt("Enter Employee ID: ");
        Employee employee = employeeService.getEmployeeById(id);
        printEmployeeList(List.of(employee));
    }

    private void searchEmployeesByName() {
        String name = readString("Enter name to search: ");
        printEmployeeList(employeeService.searchEmployeesByName(name));
    }

    private void updateEmployee() {
        int id = readInt("Enter Employee ID to update: ");
        Employee existing = employeeService.getEmployeeById(id);
        System.out.println("Press Enter to keep current value shown in brackets.");

        String firstName = readStringWithDefault("First Name", existing.getFirstName());
        String lastName = readStringWithDefault("Last Name", existing.getLastName());
        String email = readStringWithDefault("Email", existing.getEmail());
        BigDecimal salary = readBigDecimalWithDefault("Salary", existing.getSalary());
        LocalDate hireDate = readDateWithDefault("Hire Date (YYYY-MM-DD)", existing.getHireDate());
        int deptId = readIntWithDefault("Department ID", existing.getDepartmentId());

        Employee updated = new Employee(id, firstName, lastName, email, salary, hireDate, deptId);
        employeeService.updateEmployee(updated);
        System.out.println("[Success] Employee ID " + id + " updated successfully.");
    }

    private void updateEmployeeSalary() {
        int id = readInt("Enter Employee ID: ");
        BigDecimal salary = readBigDecimal("Enter new salary: ");
        employeeService.updateEmployeeSalary(id, salary);
        System.out.printf("[Success] Salary updated to %,.2f for employee ID %d.%n", salary, id);
    }

    private void deleteEmployee() {
        int id = readInt("Enter Employee ID to delete: ");
        employeeService.deleteEmployee(id);
        System.out.println("[Success] Employee ID " + id + " deleted successfully.");
    }

    private void filterEmployeesByDepartment() {
        int departmentId = readInt("Enter Department ID: ");
        printEmployeeList(employeeService.getEmployeesByDepartment(departmentId));
    }

    private void filterEmployeesBySalaryRange() {
        BigDecimal min = readBigDecimal("Enter minimum salary: ");
        BigDecimal max = readBigDecimal("Enter maximum salary: ");
        printEmployeeList(employeeService.getEmployeesBySalaryRange(min, max));
    }

    // ==================== DEPARTMENT MENU ====================

    private void handleDepartmentMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Department Management ---");
            System.out.println("1. Add Department");
            System.out.println("2. View All Departments");
            System.out.println("3. Search Department by ID");
            System.out.println("4. Update Department");
            System.out.println("5. Delete Department");
            System.out.println("0. Back to Main Menu");

            int choice = readInt("Select an option: ");
            switch (choice) {
                case 1 -> executeSafely(this::addDepartment);
                case 2 -> executeSafely(this::viewAllDepartments);
                case 3 -> executeSafely(this::searchDepartmentById);
                case 4 -> executeSafely(this::updateDepartment);
                case 5 -> executeSafely(this::deleteDepartment);
                case 0 -> back = true;
                default -> System.out.println("[Error] Invalid option. Please choose 0-5.");
            }
        }
    }

    private void addDepartment() {
        String name = readString("Department Name: ");
        String location = readString("Location: ");
        Department saved = departmentService.addDepartment(new Department(name, location));
        System.out.println("[Success] Department added with ID: " + saved.getDepartmentId());
    }

    private void viewAllDepartments() {
        printDepartmentList(departmentService.getAllDepartments());
    }

    private void searchDepartmentById() {
        int id = readInt("Enter Department ID: ");
        Department dept = departmentService.getDepartmentById(id);
        printDepartmentList(List.of(dept));
    }

    private void updateDepartment() {
        int id = readInt("Enter Department ID to update: ");
        Department existing = departmentService.getDepartmentById(id);
        System.out.println("Press Enter to keep current value shown in brackets.");

        String name = readStringWithDefault("Department Name", existing.getDepartmentName());
        String location = readStringWithDefault("Location", existing.getLocation());

        departmentService.updateDepartment(new Department(id, name, location));
        System.out.println("[Success] Department ID " + id + " updated successfully.");
    }

    private void deleteDepartment() {
        int id = readInt("Enter Department ID to delete: ");
        departmentService.deleteDepartment(id);
        System.out.println("[Success] Department ID " + id + " deleted successfully.");
    }

    // ==================== REPORTS MENU ====================

    private void handleReportsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Reports and Analytics ---");
            System.out.println("1. Total Employee Count");
            System.out.println("2. Average Salary");
            System.out.println("3. Highest-Paid Employee");
            System.out.println("4. Lowest-Paid Employee");
            System.out.println("5. Department-Wise Employee Count");
            System.out.println("6. Department-Wise Average Salary");
            System.out.println("0. Back to Main Menu");

            int choice = readInt("Select an option: ");
            switch (choice) {
                case 1 -> executeSafely(this::showTotalEmployeeCount);
                case 2 -> executeSafely(this::showAverageSalary);
                case 3 -> executeSafely(this::showHighestPaidEmployee);
                case 4 -> executeSafely(this::showLowestPaidEmployee);
                case 5 -> executeSafely(this::showDepartmentWiseEmployeeCount);
                case 6 -> executeSafely(this::showDepartmentWiseAverageSalary);
                case 0 -> back = true;
                default -> System.out.println("[Error] Invalid option. Please choose 0-6.");
            }
        }
    }

    private void showTotalEmployeeCount() {
        System.out.println("Total Employees: " + reportService.getTotalEmployeeCount());
    }

    private void showAverageSalary() {
        System.out.printf("Average Salary: %,.2f%n", reportService.getAverageSalary());
    }

    private void showHighestPaidEmployee() {
        Optional<Employee> emp = reportService.getHighestPaidEmployee();
        if (emp.isPresent()) {
            System.out.println("Highest-Paid Employee:");
            printEmployeeList(List.of(emp.get()));
        } else {
            System.out.println("No employees found.");
        }
    }

    private void showLowestPaidEmployee() {
        Optional<Employee> emp = reportService.getLowestPaidEmployee();
        if (emp.isPresent()) {
            System.out.println("Lowest-Paid Employee:");
            printEmployeeList(List.of(emp.get()));
        } else {
            System.out.println("No employees found.");
        }
    }

    private void showDepartmentWiseEmployeeCount() {
        Map<String, Integer> counts = reportService.getDepartmentWiseEmployeeCount();
        if (counts.isEmpty()) {
            System.out.println("No departments found.");
            return;
        }
        System.out.printf("%-25s %10s%n", "Department", "Employees");
        System.out.println("------------------------------------");
        counts.forEach((dept, count) -> System.out.printf("%-25s %10d%n", dept, count));
    }

    private void showDepartmentWiseAverageSalary() {
        Map<String, BigDecimal> averages = reportService.getDepartmentWiseAverageSalary();
        if (averages.isEmpty()) {
            System.out.println("No departments found.");
            return;
        }
        System.out.printf("%-25s %15s%n", "Department", "Average Salary");
        System.out.println("-----------------------------------------");
        averages.forEach((dept, avg) -> System.out.printf("%-25s %,15.2f%n", dept, avg));
    }

    // ==================== HELPERS & FORMATTING ====================

    private void executeSafely(Runnable action) {
        try {
            action.run();
        } catch (EmployeeNotFoundException | IllegalArgumentException | IllegalStateException e) {
            System.out.println("[Error] " + e.getMessage());
        } catch (DatabaseException e) {
            System.out.println("[Database Error] " + e.getMessage());
        }
    }

    private void printEmployeeList(List<Employee> employees) {
        if (employees.isEmpty()) {
            System.out.println("No employees found.");
            return;
        }
        System.out.printf("%-5s %-15s %-15s %-28s %12s %-12s %-6s%n",
                "ID", "First Name", "Last Name", "Email", "Salary", "Hire Date", "DeptID");
        System.out.println("------------------------------------------------------------------------------------------------");
        for (Employee e : employees) {
            System.out.printf("%-5d %-15s %-15s %-28s %,12.2f %-12s %-6d%n",
                    e.getEmployeeId(),
                    e.getFirstName(),
                    e.getLastName(),
                    e.getEmail(),
                    e.getSalary(),
                    e.getHireDate(),
                    e.getDepartmentId());
        }
    }

    private void printDepartmentList(List<Department> departments) {
        if (departments.isEmpty()) {
            System.out.println("No departments found.");
            return;
        }
        System.out.printf("%-6s %-25s %-20s%n", "ID", "Department Name", "Location");
        System.out.println("-----------------------------------------------------");
        for (Department d : departments) {
            System.out.printf("%-6d %-25s %-20s%n",
                    d.getDepartmentId(),
                    d.getDepartmentName(),
                    d.getLocation());
        }
    }

    private String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private String readStringWithDefault(String label, String currentValue) {
        System.out.print(label + " [" + currentValue + "]: ");
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? currentValue : input;
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("[Error] Please enter a valid integer.");
            }
        }
    }

    private int readIntWithDefault(String label, int currentValue) {
        while (true) {
            System.out.print(label + " [" + currentValue + "]: ");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                return currentValue;
            }
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("[Error] Please enter a valid integer.");
            }
        }
    }

    private BigDecimal readBigDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return new BigDecimal(line);
            } catch (NumberFormatException e) {
                System.out.println("[Error] Please enter a valid decimal number.");
            }
        }
    }

    private BigDecimal readBigDecimalWithDefault(String label, BigDecimal currentValue) {
        while (true) {
            System.out.print(label + " [" + currentValue + "]: ");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                return currentValue;
            }
            try {
                return new BigDecimal(line);
            } catch (NumberFormatException e) {
                System.out.println("[Error] Please enter a valid decimal number.");
            }
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return LocalDate.parse(line);
            } catch (DateTimeParseException e) {
                System.out.println("[Error] Please enter a valid date in YYYY-MM-DD format.");
            }
        }
    }

    private LocalDate readDateWithDefault(String label, LocalDate currentValue) {
        while (true) {
            System.out.print(label + " [" + currentValue + "]: ");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                return currentValue;
            }
            try {
                return LocalDate.parse(line);
            } catch (DateTimeParseException e) {
                System.out.println("[Error] Please enter a valid date in YYYY-MM-DD format.");
            }
        }
    }
}
