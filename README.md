# HR Administration Management System

A desktop **HR administration** application written in **Java (Swing)** that manages employees, departments, and payroll for an organisation. Built as a Computer Programming course project using the NetBeans/Ant toolchain, with data persisted to disk via Java object serialization.

## Features

- **Employee management** — add, edit, and remove employees with auto-generated unique IDs
- **Department management** — create departments and assign employees to them
- **Payroll** — generate payroll reports per employee/department
- **Persistent storage** — records are saved to a local `employees.dat` file (Java serialization), so data survives between runs
- **Swing GUI** — form-based dialogues for the main menu, employees, and departments

## Tech stack

- **Java** (Swing for the GUI)
- **Apache Ant** build (`build.xml`) — NetBeans project
- **File-based persistence** (Java object serialization)

## Project structure

```
src/
├── Main/
│   └── HR_Administration_Driver.java     # application entry point
├── GUI/
│   ├── MainMenuFormdialogue.java         # main menu
│   ├── EmployeeFormdialogue.java         # employee form
│   ├── DepartmentFormdialogue.java       # department form
│   └── GUIManager.java                   # window/navigation manager
├── hr_administration_system/
│   ├── Employee.java                     # employee model
│   ├── Department.java                   # department model
│   └── HR_Administration.java            # core business logic
└── Generators/
    ├── IDGenerator.java                  # unique ID generation
    └── PayrollReportGenerator.java       # payroll report logic
```

## Getting started

### Prerequisites
- **JDK 8+**
- **Apache NetBeans** (recommended) or Apache Ant

### Run with NetBeans
1. Open the project folder in NetBeans (it is detected as an Ant project).
2. Press **Run** (F6), or right-click the project → **Run**.

### Run with Ant (command line)
```bash
ant clean jar
java -jar dist/HR_Administration_Management_System.jar
```

## About

Built as part of the **Computer Programming** module at **Bahrain Polytechnic**.
