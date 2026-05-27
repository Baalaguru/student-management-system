# STUDENT MANAGEMENT SYSTEM

## MINI PROJECT REPORT

Submitted by

**[YOUR NAME]**  
**[YOUR ENROLLMENT NUMBER]**

Under the Guidance of

**[GUIDE NAME]**  
**[DESIGNATION / DEPARTMENT]**

in partial fulfillment for the award of the degree of

**MASTER OF COMPUTER APPLICATIONS**

**DIRECTORATE OF ONLINE EDUCATION**  
**SRM INSTITUTE OF SCIENCE AND TECHNOLOGY**  
**KATTANKULATHUR - 603 203**

**MAY 2026**

---

# BONAFIDE CERTIFICATE

This Mini Project Work Report titled **"STUDENT MANAGEMENT SYSTEM"** is submitted by **[YOUR NAME] [YOUR ENROLLMENT NUMBER]**, who carried out the Mini Project Work under my supervision. Certified further, that to the best of my knowledge, the work reported herein does not form any other internship report or dissertation based on which a degree or award was conferred on an earlier occasion on this or any other candidate.

Guide Signature: ____________________

Internal Examiner: ____________________

External Examiner: ____________________

---

# CERTIFICATE OF MINI PROJECT WORK

This is to certify that **[YOUR NAME] [YOUR ENROLLMENT NUMBER]** has undergone mini project work during the period from **[START DATE]** to **[END DATE]** under the guidance of **[GUIDE NAME]**.

This work has been carried out in partial fulfillment of the requirements for the award of the degree of **MASTER OF COMPUTER APPLICATIONS**.

---

# Abstract

The goal of this project is to create a desktop-based **Student Management System** that helps an educational institution manage student academic records in an organized and efficient manner. The application is developed using **Java JDK 17**, **Swing**, **JDBC**, **MySQL**, and **FlatLaf** for a modern user interface.

The system provides an admin login facility and allows the administrator to manage student details, course details, grades, and attendance records. Student records can be added, updated, deleted, searched, and displayed in a table format. The grades module stores subject-wise marks and semester information and calculates letter grades and GPA. The attendance module records present, absent, and late status for each student and displays attendance percentage.

The application follows a layered design with separate packages for user interface, data access objects, model classes, utilities, and database connection. This improves readability, maintainability, and future enhancement. The final result is a functional Java desktop application that reduces manual record maintenance and improves the speed and accuracy of student data management.

---

# Contents

1. Introduction  
2. Theoretical Background  
   2.1 Desktop Application Development  
   2.2 Project Requirements  
   2.3 Java JDK 17  
   2.4 Java Swing  
   2.5 JDBC  
   2.6 MySQL Database  
   2.7 Maven  
   2.8 Software Development Life Cycle Model  
3. Practical Implementation  
   3.1 Application Overview  
   3.2 Database Design  
   3.3 Package Structure  
   3.4 User Interface Implementation  
   3.5 DAO Layer Implementation  
   3.6 Validation and Utility Implementation  
   3.7 Output Screens  
4. Conclusion  
5. References

---

# 1 Introduction

Educational institutions manage a large amount of student information every academic year. This information includes student personal details, course details, subject marks, semester grades, and attendance records. When these details are maintained manually using registers or spreadsheets, it becomes difficult to search, update, and summarize the information quickly.

The **Student Management System** is developed to solve this problem by providing a centralized desktop application. The system stores all information in a MySQL database and allows the administrator to perform daily academic data management operations through a graphical user interface.

The application includes secure admin login, student management, course mapping, grade management, GPA calculation, and attendance tracking. Java Swing is used to design the interface, JDBC is used to connect Java with MySQL, and FlatLaf is used to provide a modern look and feel.

The main objective of this project is to reduce manual work, avoid duplicate records, make student data easy to retrieve, and provide a simple system that can be used in an academic office environment.

## Objectives of the Project

- To design a Java desktop application for student record management.
- To provide secure admin login.
- To maintain student personal and academic details.
- To manage courses and assign students to courses.
- To record subject-wise marks and calculate letter grades and GPA.
- To mark and view attendance records.
- To store all data in a MySQL database using JDBC.
- To create a simple and user-friendly Swing interface.

---

# 2 Theoretical Background

## 2.1 Desktop Application Development

Desktop application development is the process of creating software that runs directly on a computer system. Unlike web applications, desktop applications do not require a browser for execution. They can provide fast interaction, direct access to local resources, and a controlled user interface.

In this project, a desktop application is suitable because the system is intended for administrative use within an institution. The administrator can run the application, login, and manage student data from one system.

## 2.2 Project Requirements

### Table 1. Hardware Requirements

| S.No | Hardware | Requirement |
|---|---|---|
| 1 | Processor | Intel Core i3 or above |
| 2 | RAM | 4 GB or above |
| 3 | Hard Disk | 500 MB free space |
| 4 | Monitor | 1366 x 768 resolution or above |
| 5 | Input Devices | Keyboard and Mouse |

### Table 2. Software Requirements

| S.No | Software | Requirement |
|---|---|---|
| 1 | Operating System | Windows 10 or above |
| 2 | Programming Language | Java JDK 17 |
| 3 | Database | MySQL 8.0 / MariaDB compatible server |
| 4 | User Interface | Java Swing |
| 5 | Look and Feel | FlatLaf |
| 6 | Database Connectivity | JDBC MySQL Connector/J |
| 7 | Build Tool | Maven |
| 8 | IDE | IntelliJ IDEA / Eclipse / VS Code |

## 2.3 Java JDK 17

Java is an object-oriented programming language used to develop platform-independent applications. JDK 17 is a Long-Term Support version of Java and provides stable features for developing desktop, web, and enterprise applications.

In this project, Java is used to create model classes, DAO classes, utility classes, and Swing user interface screens. Object-oriented principles are followed by separating classes based on responsibility.

## 2.4 Java Swing

Java Swing is a GUI toolkit used for building desktop applications. It provides components such as JFrame, JPanel, JTable, JButton, JTextField, JComboBox, JDialog, and JTabbedPane.

In this project, Swing is used to create the login screen, main dashboard, student panel, grade panel, attendance panel, and student form dialog.

## 2.5 JDBC

JDBC stands for Java Database Connectivity. It is an API that allows Java applications to connect with databases and execute SQL statements. JDBC supports operations such as insert, update, delete, and select.

In this project, JDBC is used through `DriverManager`, `Connection`, `PreparedStatement`, and `ResultSet`. PreparedStatement is used for all SQL queries to improve safety and avoid SQL injection.

## 2.6 MySQL Database

MySQL is a relational database management system used to store structured data in tables. It supports primary keys, foreign keys, unique constraints, and relational operations.

In this project, MySQL stores admin, course, student, grade, and attendance information. Foreign key constraints are used to maintain relationships between tables.

## 2.7 Maven

Maven is a Java build automation tool. It manages project dependencies, compiler configuration, and build plugins. In this project, Maven is used to configure Java 17, MySQL Connector/J, FlatLaf, and the JAR manifest main class.

## 2.8 Software Development Life Cycle Model

The project follows a simple waterfall-style development approach. First, the requirements were identified. Then the database schema and application structure were designed. After that, model classes, DAO classes, utility classes, and user interface screens were implemented. Finally, the application was tested with sample student data.

### Table 3. Development Phases

| Phase | Description |
|---|---|
| Requirement Analysis | Identify modules such as login, students, grades, and attendance |
| Design | Prepare database tables and package structure |
| Implementation | Develop Java classes and Swing screens |
| Testing | Test login, CRUD, GPA, and attendance operations |
| Deployment | Run the application with MySQL database |

---

# 3 Practical Implementation

## 3.1 Application Overview

The Student Management System is a Java Swing desktop application. The administrator first logs in using valid credentials. After successful login, the main dashboard opens with three tabs: Students, Grades, and Attendance.

The Students tab displays all student records in a table. The administrator can search students by name or ID, add a new student, edit an existing student, delete a student, and refresh the list.

The Grades tab allows the administrator to select a student, view grades, add subject marks, delete grades, calculate letter grades, and display GPA.

The Attendance tab allows the administrator to mark attendance for a selected student on a selected date. It displays attendance history and percentage using a progress bar.

### Figure 1. Application Architecture

[Insert Image: Application Architecture Diagram]

Use image file:

`report_images/application_architecture_diagram.png`

Optional additional flow image:

`report_images/simple_application_flow_diagram.png`

## 3.2 Database Design

The database used in this project is named `sms_db`. It contains five main tables: admin, courses, students, grades, and attendance.

### Table 4. Database Tables

| S.No | Table Name | Purpose |
|---|---|---|
| 1 | admin | Stores admin login credentials |
| 2 | courses | Stores course name, department, and duration |
| 3 | students | Stores student profile and course mapping |
| 4 | grades | Stores subject marks and semester details |
| 5 | attendance | Stores date-wise student attendance status |

### Figure 2. Database Schema

[Insert Image: Database Schema Diagram]

Use image file:

`report_images/er_diagram_schema_sql.png`

### Table 5. Important Database Fields

| Table | Important Fields |
|---|---|
| admin | admin_id, username, password |
| courses | course_id, course_name, department, duration_years |
| students | student_id, full_name, email, phone, dob, course_id, enrolled_at |
| grades | grade_id, student_id, subject, marks, semester |
| attendance | att_id, student_id, date, status |

## 3.3 Package Structure

The application code is divided into separate packages. This separation improves readability and makes the project easier to maintain.

### Table 6. Java Package Structure

| Package | Description |
|---|---|
| com.sms | Contains the main entry point class |
| com.sms.db | Contains database connection class |
| com.sms.model | Contains Java model classes |
| com.sms.dao | Contains database access classes |
| com.sms.ui | Contains Swing user interface classes |
| com.sms.util | Contains validation and grade calculation utilities |

### Table 7. Main Java Classes

| Class Name | Purpose |
|---|---|
| Main.java | Starts the application and applies FlatLaf look and feel |
| DBConnection.java | Creates and manages JDBC database connection |
| AdminDAO.java | Validates admin login |
| StudentDAO.java | Performs student CRUD operations |
| CourseDAO.java | Loads course records |
| GradeDAO.java | Manages marks and GPA |
| AttendanceDAO.java | Marks and loads attendance |
| LoginFrame.java | Displays admin login screen |
| MainDashboard.java | Displays main tabbed dashboard |
| StudentPanel.java | Displays student management table |
| StudentFormDialog.java | Displays add/edit student form |
| GradePanel.java | Displays grades module |
| AttendancePanel.java | Displays attendance module |

## 3.4 User Interface Implementation

The user interface is implemented using Java Swing. The application starts with `LoginFrame`. After successful login, it opens `MainDashboard`, which contains tabs for Students, Grades, and Attendance.

FlatLaf is used to improve the appearance of Swing components and provide a modern light theme.

### Figure 3. Login Screen

[Insert Image: Login Screen]

Use image file:

`screenshots/01_login_screen.png`

The login screen contains username and password fields. If the entered credentials are correct, the dashboard opens. If the fields are empty or invalid, an error message is displayed.

### Figure 4. Main Dashboard with Students Page

[Insert Image: Students Page]

Use image file:

`screenshots/02_students_page.png`

The Students page displays records in a JTable. The administrator can search, add, edit, delete, and refresh student data.

### Figure 5. Add Student Dialog

[Insert Image: Add Student Dialog]

Use image file:

`screenshots/05_add_student_dialog.png`

The Add Student dialog accepts name, email, phone, date of birth, and course. The course list is loaded from the database.

### Figure 6. Grades Page

[Insert Image: Grades Page]

Use image file:

`screenshots/03_grades_page.png`

The Grades page allows selection of a student and displays grade records. It calculates letter grade using marks and GPA using average marks.

### Figure 7. Attendance Page

[Insert Image: Attendance Page]

Use image file:

`screenshots/04_attendance_page.png`

The Attendance page records present, absent, and late status. It also shows attendance percentage using a progress bar.

## 3.5 DAO Layer Implementation

The DAO layer is responsible for communication between the Java application and MySQL database. Each DAO class contains SQL queries related to one module.

PreparedStatement is used for all database operations. This makes the SQL execution safer and cleaner.

### Table 8. DAO Classes and Methods

| DAO Class | Important Methods |
|---|---|
| AdminDAO | login(username, password) |
| CourseDAO | getAllCourses() |
| StudentDAO | getAllStudents(), getStudentById(), addStudent(), updateStudent(), deleteStudent() |
| GradeDAO | getGradesByStudent(), getGPA(), addGrade(), deleteGrade() |
| AttendanceDAO | getAttendanceByStudent(), getAttendancePercentage(), markAttendance() |

### Figure 8. DBConnection Code

[Insert Image: DBConnection Code Screenshot]

Suggested image: take screenshot of `src/main/java/com/sms/db/DBConnection.java`.

### Figure 9. StudentDAO Code

[Insert Image: StudentDAO Code Screenshot]

Suggested image: take screenshot of `src/main/java/com/sms/dao/StudentDAO.java`.

## 3.6 Validation and Utility Implementation

The utility package contains helper classes used across the application.

`Validator.java` validates required fields, email format, phone number format, and marks range. `GradeCalculator.java` converts marks into letter grades and GPA values.

### Table 9. Validation Rules

| Field | Validation |
|---|---|
| Name | Must not be empty |
| Email | Must not be empty and must match email format |
| Phone | Optional, but if entered must contain 10 to 15 digits |
| Marks | Must be numeric and between 0 and 100 |
| Date | Must follow YYYY-MM-DD format |

### Table 10. Grade Calculation

| Marks Range | Letter Grade | GPA |
|---|---|---|
| 90 and above | A | 4.0 |
| 80 to 89 | B | 3.5 |
| 70 to 79 | C | 3.0 |
| 60 to 69 | D | 2.5 |
| Below 60 | F | 2.0 |

## 3.7 Output Screens

The final application was tested with sample student data. The output screens show that the application can login, display student records, manage grades, and track attendance.

### Table 11. Output Screens

| Figure No | Screen | Image Name |
|---|---|---|
| Figure 3 | Login Screen | screenshots/01_login_screen.png |
| Figure 4 | Students Page | screenshots/02_students_page.png |
| Figure 5 | Add Student Dialog | screenshots/05_add_student_dialog.png |
| Figure 6 | Grades Page | screenshots/03_grades_page.png |
| Figure 7 | Attendance Page | screenshots/04_attendance_page.png |

---

# 4 Conclusion

The Student Management System project successfully demonstrates a Java desktop application integrated with a MySQL database. The system provides a secure login screen and separate modules for student management, grade management, and attendance tracking.

The project reduces manual work by allowing the administrator to store and retrieve student records quickly. The use of JTable makes it easy to view records, while form dialogs allow adding and editing data. The grades module calculates letter grade and GPA, and the attendance module calculates attendance percentage.

The application follows a structured design by separating UI, DAO, model, database, and utility classes. This makes the project easier to understand and extend in the future.

Future enhancements can include password encryption, student report generation, role-based access, export to PDF or Excel, dashboard charts, and backup/restore options.

---

# References

1. Oracle Java Documentation, https://docs.oracle.com/en/java/  
2. Java Swing Tutorial, https://docs.oracle.com/javase/tutorial/uiswing/  
3. JDBC Documentation, https://docs.oracle.com/javase/8/docs/technotes/guides/jdbc/  
4. MySQL Documentation, https://dev.mysql.com/doc/  
5. Maven Documentation, https://maven.apache.org/  
6. FlatLaf Documentation, https://www.formdev.com/flatlaf/  
7. GeeksforGeeks Java Swing Tutorials, https://www.geeksforgeeks.org/java-swing/  
8. GeeksforGeeks JDBC Tutorial, https://www.geeksforgeeks.org/introduction-to-jdbc/  

---

# Image Checklist for Report Preparation

Use these image placeholders while preparing the final report:

| Placeholder in Report | Actual Image / Screenshot to Insert |
|---|---|
| [Insert Image: Application Architecture Diagram] | report_images/application_architecture_diagram.png |
| [Insert Image: Simple Application Flow Diagram] | report_images/simple_application_flow_diagram.png |
| [Insert Image: Database Schema Diagram] | report_images/er_diagram_schema_sql.png |
| [Insert Image: Login Screen] | screenshots/01_login_screen.png |
| [Insert Image: Students Page] | screenshots/02_students_page.png |
| [Insert Image: Add Student Dialog] | screenshots/05_add_student_dialog.png |
| [Insert Image: Grades Page] | screenshots/03_grades_page.png |
| [Insert Image: Attendance Page] | screenshots/04_attendance_page.png |
| [Insert Image: DBConnection Code Screenshot] | Screenshot of DBConnection.java |
| [Insert Image: StudentDAO Code Screenshot] | Screenshot of StudentDAO.java |
