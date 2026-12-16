# CampusQuest - Java Console-Based Application

CampusQuest is a Java console-based student and campus management application.
It uses object-oriented Java and JDBC to connect to a MySQL database.

## Technologies

- Java 25 and object-oriented programming (OOP)
- JDBC
- MySQL
- Maven

## Features

- Student and teacher roles with role-based login.
- Student and teacher profile views.
- Subject listings and teacher subject assignments.
- Timetables and assignments.
- Student attendance summaries.
- Quests with progress and XP/Karma rewards.
- Student leaderboard.
- Student registration and teacher registration with pending approval.

## Setup

### Prerequisites

- Java 25
- MySQL Server
- MySQL Workbench (optional, for running the SQL setup script)

### Database

1. Back up the database before making schema changes.
2. Open `database_setup.sql` in MySQL Workbench and run its table setup against
   the MySQL server. The script does not drop existing tables or data.
3. Before running its trigger definitions, inspect the existing triggers listed
   by the script and create only the missing CampusQuest triggers.

The database URL and JDBC driver are read from
`src/main/resources/application.properties`. Set database credentials in
environment variables; do not commit credentials. `DB_URL` optionally overrides
the configured URL.

In PowerShell, set credentials for the current terminal:

```powershell
$env:DB_USERNAME = "<your database username>"
$env:DB_PASSWORD = "<your database password>"
```

## Compile and test

```powershell
.\mvnw.cmd clean test
```

## Run

From the `backend` directory, compile first with `.\mvnw.cmd compile`, then run:

```powershell
java -cp "target/classes;Lib/*" CampusQuestBackend.main.CampusQuest
```

The Java main class is `CampusQuestBackend.main.CampusQuest`.

## Package structure

- `main`: application entry point and top-level navigation.
- `db`: shared JDBC connection setup.
- `model`: user, student, teacher, quest, subject, assignment, timetable,
  attendance, and leaderboard data.
- `dao`: SQL queries, JDBC resource handling, and result mapping.
- `service`: authentication, validation, transaction coordination, and
  application operations.
- `menu`: login, registration, and role-specific dashboards.
- `util`: console input and PBKDF2 password hashing.

Java sources and tests are under `src/main/java` and `src/test/java`. The
`Lib/` directory contains the project JAR files.
