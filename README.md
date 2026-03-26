# Gym Management System - Project Context

This document is designed to provide a complete overview of the Gym Management System. It explains the project's structure, database logic, recent fixes, and execution flow. **You can provide this README entirely to Claude (or any LLM) to instantly give it context before asking it to review or modify the code.**

## 1. Project Overview

The Gym Management System is a **core Java desktop application** built using **Swing** for the UI and **JDBC** (MySQL) for data persistence. It manages gym members, trainers, attendance, memberships, and diet/workout plans.

### Tech Stack
- **Language**: Java 8+ (Pure Java, no build tools like Maven/Gradle are strictly enforced)
- **UI Framework**: Java Swing
- **Database**: MySQL (via `mysql-connector-j-9.6.0.jar`)
- **Compilation/Execution**: Handled natively by custom batch/PowerShell scripts traversing the directory.

## 2. Directory Structure

- `JAVA PROJECT\GYM MANAGEMENT SYSTEM\src\`
  - `Main.java`: The entry point. Launches the `MainFrame`.
  - `gymmanagement\db\DBConnection.java`: Handles the MySQL database connection logic.
  - `gymmanagement\service\GymService.java`: The core backend service. Contains business logic for member registration, attendance, AI recipe handling, and database interactions. **(This is the most critical file for code review!)**
  - `gymmanagement\model\`: Contains all POJOs (Plain Old Java Objects) representing domain entities like `Member`, `WorkoutPlan`, `DietMeal`, etc.
  - `gymmanagement\ui\`: Contains all GUI elements, custom colors, screens, and sidebars.
- `JAVA PROJECT\lib\`
  - Contains the downloaded database driver `mysql-connector-j-9.6.0.jar`.
- `Root Scripts`:
  - `launcher.bat`: Compiles the whole project directly using `javac` and launches it using `java`. It falls back to bundled IntelliJ JDKs if system-wide `javac` is missing.
  - `download-dependencies.bat`: Safely downloads the required MySQL connector if it is missing from the `lib/` folder.
  - `run-project.ps1`: An alternative PowerShell script for execution.

## 3. Execution & Compilation Flow

Since the project lacks Maven/Gradle, `launcher.bat` automates the build process:
1. It locates `javac.exe`.
2. It lists all `.java` files within the `src/` directory and dumps them into `sources.txt`.
3. It compiles them using `javac -cp "lib/mysql-connector..." -d "out/build-check" @sources.txt`.
4. It launches the application pointing the classpath to the newly built `.class` files in the `out/` folder.

## 4. Database & Service Logic (Important for Reviewers)

### The `DBConnection.java`
The system is built to be resilient. It attempts to connect to a MySQL database at `jdbc:mysql://localhost:3306/gym_management_system` with user `root`.
- It accepts environment variables `GYM_DB_URL`, `GYM_DB_USER`, and `GYM_DB_PASSWORD`.
- If the database is completely unavailable, the app **does not crash**. Instead, `GymService.java` catches this and smoothly degrades into an **in-memory demo mode**, populating lists with seed data so the UI remains fully functional.

### Core Business Logic (`GymService.java`)
All heavy lifting happens in `GymService.java`. It acts as the intermediary between the UI side and the Database side.
- **Member Registration & Updates**: Handles adding new members and assigning them Expiration Dates and Trainers.
- **Admin Authentication**: Contains an Admin Lockout feature (Admin gets locked out for 30 seconds after 3 failed attempts).
- **Recent Bug Fixes to Note**:
  - *Renewal Expiration Flaw Fixed*: When members renewed their membership while they still had days left, previous versions of the codebase would overwrite their start date to `LocalDate.now()`, erasing their remaining days. This was fixed so new renewals securely append to the existing `current.getMembership().getExpiryDate()`.
  - *Plan Upgrade Flaw Fixed*: Upgrading from "Monthly" to "Yearly" used to incorrectly retain the old Monthly expiration date. This was fixed to recalculate dates properly when plan logic changes.

## 5. Tips for LLM Code Review

If you are passing this to Claude to review the project, you should provide:
1. This `README.md` file (for full architectural context).
2. `GymService.java` (for business logic validation, security checks, and SQL injection checks).
3. `DBConnection.java` (for database initialization review).
4. `MainFrame.java` or specific UI files if you need GUI improvements.

*Note for Claude/LLM Reviewer: Pay special attention to the `PreparedStatement` usages in `GymService.java` to ensure no UI strings are concatenated into queries directly.*
