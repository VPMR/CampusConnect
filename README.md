# Campus Connect

A web-based college event management and student registration system developed as an OOPs and DBMS project.

## Live Website

**[Open Campus Connect](https://campus-connect-g25s.onrender.com)**

## Project Overview

Campus Connect provides a central platform for students to explore college events and register for them. Administrators can manage event information through an admin interface.

The live website is a **demo**: it runs on sample events held in memory (`src/DemoDatabase.java`), which reset on restart. Set `DEMO_MODE=false` and the `DB_*` variables to use MySQL.

## Main Features

- View college events.
- Student event registration.
- Admin login.
- Add and manage events through the admin interface.
- Seat limits, waitlist and QR ticket check-in.
- Store event and registration data in a database.

## Technologies Used

- **Frontend:** HTML, CSS, JavaScript
- **Backend:** Java Servlets
- **Database:** MySQL
- **Server:** Apache Tomcat
- **Deployment:** Render
- **Demo database:** H2 (in memory)

## Database

The project uses the `campusconnect` database.

Main tables:
- `events` — stores event information.
- `student_registrations` — stores student registration information.

## Seats, waitlist and check-in

- An event can have a seat limit. Extra students join a waitlist.
- Cancelling (or adding seats) moves the first waiting student up automatically.
- Each confirmed student gets a QR ticket, which works once.

**How overselling is prevented:** registering first locks the event's row with `SELECT ... FOR UPDATE` inside a transaction, so two students can't both take the last seat. See `src/RegistrationService.java`.

## Tests

`test/RegistrationServiceTest.java` runs against a real test database, including 60 students booking 10 seats at the same moment. GitHub Actions runs it on MySQL for every push.

The tests empty the tables, so never point them at the live database.

## Upgrading an existing database

The app adds any missing columns by itself when it first connects (`src/DatabaseUpgrade.java`). For a new database, run `sql/schema.sql` first.

## Repository

**[View the source code on GitHub](https://github.com/VPMR/CampusConnect)**

## Running the Project

The deployed website can be accessed using the Live Website link above. To run locally, configure Java, Apache Tomcat, MySQL, and the required database connection settings.

**Note:** Keep database passwords and other credentials private. Configure them using environment variables rather than committing secrets to GitHub.
