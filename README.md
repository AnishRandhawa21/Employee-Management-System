# Employee Management System

A console-based Employee Management System built using **Core Java, JDBC, PostgreSQL, and Maven**. The application allows users to manage employees and departments, perform database operations, and generate salary and department-wise reports.

## Features

### Employee Management
- Add new employees.
- View all employees.
- Search employees by ID or name.
- Update employee information.
- Update employee salaries.
- Delete employees.
- Filter employees by department.
- Filter employees by salary range.

### Department Management
- Add departments.
- View all departments.
- Search departments by ID.
- Update department details.
- Delete departments.
- Prevent deletion of departments that have assigned employees.

### Reports & Analytics
- Total employee count.
- Average employee salary.
- Highest-paid employee.
- Lowest-paid employee.
- Department-wise employee count.
- Department-wise average salary.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 17 | Core application development |
| JDBC | Database connectivity |
| PostgreSQL | Relational database |
| Maven | Build and dependency management |
| JUnit 5 | Unit testing |

## Project Architecture

The application follows a layered architecture to separate responsibilities and improve maintainability.

```text
User
  |
  v
ConsoleMenu
  |
  v
Service Layer
  |
  v
DAO Layer
  |
  v
DatabaseConnection
  |
  v
PostgreSQL
```

### Layer Responsibilities

- **Model:** Represents application entities such as Employee and Department.
- **Console/UI:** Handles user input and displays application menus.
- **Service:** Contains business logic and input validation.
- **DAO:** Handles database operations using JDBC and SQL.
- **Database:** Manages PostgreSQL connections.
- **Exception:** Contains custom application exceptions.
- **Util:** Provides reusable validation and utility methods.

## Database Design

The application uses two primary tables:

### Departments

| Column | Description |
|---|---|
| department_id | Primary key |
| department_name | Unique department name |
| location | Department location |

### Employees

| Column | Description |
|---|---|
| employee_id | Primary key |
| first_name | Employee first name |
| last_name | Employee last name |
| email | Unique employee email |
| salary | Employee salary |
| hire_date | Employee joining date |
| department_id | Foreign key referencing departments |

**Relationship:** One department can have multiple employees.

## Getting Started

### Prerequisites

Install the following:

- JDK 17 or newer
- PostgreSQL
- IntelliJ IDEA or another Java IDE
- Maven (or IntelliJ's Maven integration)

### 1. Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/employee-management-system.git
```

Navigate to the project directory:

```bash
cd employee-management-system
```

### 2. Create the Database

Open PostgreSQL and execute:

```sql
CREATE DATABASE employee_management;
```

### 3. Create Database Tables

Execute the SQL script located at:

```text
src/main/resources/schema.sql
```

### 4. Configure Database Connection

Create a file named `db.properties` inside:

```text
src/main/resources/
```

Add your PostgreSQL credentials:

```properties
db.url=jdbc:postgresql://localhost:5432/employee_management
db.username=postgres
db.password=YOUR_POSTGRES_PASSWORD
```

Replace the username and password with your local PostgreSQL credentials.

**Important:** Never commit your actual database password to GitHub. Keep `db.properties` excluded through `.gitignore`.

### 5. Build the Project

Run:

```bash
mvn clean compile
```

### 6. Run Tests

```bash
mvn test
```

### 7. Run the Application

Run `Main.java` from your IDE.

Alternatively, if the Maven Exec Plugin is configured:

```bash
mvn exec:java -Dexec.mainClass="com.employee.Main"
```

## Application Menu

The application provides three main modules:

```text
========================================
       EMPLOYEE MANAGEMENT SYSTEM
========================================

1. Employee Management
2. Department Management
3. Reports and Analytics
4. Exit

Enter your choice:
```

## Key Concepts Demonstrated

- Object-Oriented Programming (OOP)
- Encapsulation and abstraction
- Layered architecture
- DAO and Service design patterns
- JDBC database connectivity
- SQL CRUD operations
- PreparedStatement and ResultSet
- Exception handling and custom exceptions
- Input validation
- Maven dependency management
- Unit testing with JUnit 5

## Future Improvements

- Build a REST API using Spring Boot.
- Add user authentication and role-based access.
- Develop a web-based user interface.
- Add employee attendance and leave management.
- Introduce pagination and advanced reporting.

## Author

**Anish Randhawa**

*Built as a Core Java project to practice object-oriented programming, JDBC, SQL, database design, and layered application architecture.*
