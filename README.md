# Home Style - Backend

REST API backend for the Home Style e-commerce platform, built with Java and Spring Boot.

## Project Logic & Features
- **Security & Auth:** Spring Security authentication with `USER` and `ADMIN` roles.
- **Users:** Registration, login, profile updates, and cascading account deletion.
- **Items & Search:** Product catalog management, stock validation, and search endpoint.
- **Favorites:** Persistent user-specific favorites list (no duplicates).
- **Orders:** Support for one `TEMP` pending order per user, auto-deletion when emptied, and transition to `CLOSE` status upon payment.

## Admin Access (Testing)
- **Username:** `admin`
- **Password:** `Admin1234!`
- **Role:** `ADMIN` (seeded automatically on startup)

## Tech Stack
- Java
- Spring Boot (Web, Security, JDBC)
- H2 Database

## How to Run
1. Open the project in IntelliJ IDEA (or your preferred Java IDE).
2. Run `SecurityApplication.java`.
3. The server will start and initialize the H2 database using `schema.sql` and `data.sql`.