# Job Application Tracker (Java + JDBC + MySQL)

A console-based application to track job applications — the companies applied to, deadlines, and current status (Applied, Assessment, Interview, Offer, Rejected). Built with core Java and SQL to solve a genuinely useful, everyday problem: keeping track of multiple job applications during placement season.

## Why this project
Unlike a generic CRUD demo, this tracks a real personal need — during placement/hiring season it's easy to lose track of which companies you've applied to, what stage each one is at, and which deadlines are approaching. This tool solves that with a simple, functional interface backed by a real database.

## Features
- Add a new job application with company, role, dates, and job link
- View all applications, sorted by most recent
- Filter applications by status
- **View upcoming deadlines** within the next 7 days (uses SQL date arithmetic: `DATE_ADD`, `BETWEEN`)
- Update application status, with every status change automatically logged to a `status_history` table (audit trail)
- **Status summary dashboard** — count of applications grouped by status using `GROUP BY`
- Delete an application

## Tech Stack
- **Language:** Java (JDK 17+)
- **Database:** MySQL
- **Connectivity:** JDBC (`mysql-connector-j`)

## Project Structure
```
job-application-tracker/
├── sql/
│   └── schema.sql          # Database schema + sample data
├── src/
│   ├── Application.java    # Model class
│   ├── DBConnection.java   # JDBC connection utility
│   ├── ApplicationDAO.java # CRUD + analytics queries
│   └── Main.java           # Console UI / entry point
└── README.md
```

## Setup Instructions

1. **Create the database**
   ```bash
   mysql -u root -p < sql/schema.sql
   ```

2. **Add the MySQL JDBC driver** to your classpath. Download `mysql-connector-j` from
   [Maven Central](https://mvnrepository.com/artifact/com.mysql/mysql-connector-j) and place the `.jar` in a `lib/` folder.

3. **Update database credentials** in `src/DBConnection.java`:
   ```java
   private static final String USER = "root";
   private static final String PASSWORD = "your_password_here";
   ```

4. **Compile and run**
   ```bash
   javac -cp "lib/mysql-connector-j-9.0.0.jar" -d out src/*.java
   java -cp "out:lib/mysql-connector-j-9.0.0.jar" Main
   ```
   *(On Windows, replace `:` with `;` in the classpath.)*

## Key Concepts Demonstrated
- Object-Oriented Programming (encapsulation, constructors, `LocalDate` handling)
- JDBC transactions (`setAutoCommit(false)` + `commit()`) when updating status and logging history together
- DAO design pattern separating SQL logic from UI logic
- SQL: `ENUM` types, foreign keys, `GROUP BY` aggregation, `DATE_ADD`/`BETWEEN` for date range queries, multi-table transactional writes
- Audit trail pattern (`status_history` table tracks every status change over time)

## Possible Extensions
- Email/desktop notification when a deadline is within 24 hours
- Export applications to CSV
- Simple charts (e.g., using JavaFX) showing applications over time by status
- Web version using Spring Boot
