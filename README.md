# Campus Services Management System

A full-stack web application that brings common student-facing campus services into one portal. Students can raise and track complaints, request college documents, register for campus events, view notices, and receive in-app notifications. Administrators can manage campus content and review service activity.

## Application screenshots

The following screenshots show the student-facing portal and a database verification example.

<table>
  <tr>
    <td align="center" width="50%">
      <strong>Login</strong><br>
      <img src="docs/screenshots/Screenshot%202026-12-28%20184325.png" alt="Campus Services Management System login page" width="100%">
    </td>
    <td align="center" width="50%">
      <strong>Student dashboard</strong><br>
      <img src="docs/screenshots/Screenshot%202026-12-28%20183915.png" alt="Student dashboard overview" width="100%">
    </td>
  </tr>
  <tr>
    <td align="center">
      <strong>Complaint submission</strong><br>
      <img src="docs/screenshots/Screenshot%202026-12-28%20183855.png" alt="Student complaint submission page" width="100%">
    </td>
    <td align="center">
      <strong>Student profile</strong><br>
      <img src="docs/screenshots/Screenshot%202026-12-28%20184007.png" alt="Student profile page" width="100%">
    </td>
  </tr>
  <tr>
    <td align="center" colspan="2">
      <strong>Database verification</strong><br>
      <img src="docs/screenshots/Screenshot%202026-12-28%20183947.png" alt="MySQL query output showing the submitted complaint record" width="100%">
    </td>
  </tr>
</table>

## Features

### Student portal
- Register and sign in with a student account.
- View and update a student profile.
- Submit complaints and track their status.
- Request common documents and follow the request lifecycle.
- Browse upcoming and past campus events, register for eligible events, and see registration status.
- Read active notices and personal notifications.

### Admin portal
- View student and complaint information.
- Change complaint status.
- Review document/service requests, update their status, and leave a note for the student.
- Create, edit, and delete events.
- View attendee lists for each event.
- Publish, edit, and delete notices.
- View operational analytics, including complaint counts and resolution rate.

### Platform
- JWT authentication and role-based access control.
- BCrypt password hashing.
- MySQL persistence with JPA.
- Centralized API validation and error responses.
- Swagger / OpenAPI documentation.
- Responsive React + TypeScript frontend.
- Backend unit tests with JUnit 5 and Mockito.
- GitHub Actions checks for backend tests and frontend production build.

## Technology stack

| Layer | Technology |
|---|---|
| Frontend | React, TypeScript, Vite, Axios |
| Backend | Java 21, Spring Boot 3.5, Spring Security |
| Persistence | Spring Data JPA, MySQL 8+ |
| Authentication | JWT (JJWT), BCrypt |
| API documentation | Springdoc OpenAPI / Swagger UI |
| Testing | JUnit 5, Mockito |
| CI | GitHub Actions |

## How the application is structured

```text
Campus-Services-Management-System/
├── backend/
│   ├── src/main/java/com/campus/
│   │   ├── config/       # Local seed data and application setup
│   │   ├── controller/   # REST endpoints
│   │   ├── dto/          # API request/response models
│   │   ├── entity/       # JPA entities
│   │   ├── exception/    # Consistent API error handling
│   │   ├── repository/   # Spring Data repositories
│   │   ├── security/    # JWT and Spring Security
│   │   └── service/     # Business rules
│   └── src/test/         # JUnit + Mockito tests
├── frontend/
│   └── src/
│       ├── components/   # Student/admin service-request screens
│       ├── services/     # API client
│       ├── Phase2App.tsx # Portal screens and navigation
│       └── styles.css    # Application design system
├── database/
│   └── schema.sql
└── docs/
    ├── API.md
    ├── ARCHITECTURE.md
    └── TESTING.md
```

## Requirements

- Java 21
- Maven 3.9+
- Node.js 20+
- MySQL 8+

## Run locally

### 1. Clone the repository

```bash
git clone https://github.com/VegirajuMahaveerVarma/Campus-Services-Management-System.git
cd Campus-Services-Management-System
```

Make sure MySQL Server is installed and running before starting the backend.

### 2. Create the database

From the repository root, run the SQL script:

```bash
mysql -u root -p < database/schema.sql
```

The script creates the `campus_services` database and its tables. Alternatively, create an empty database with that name and let the local JPA setting update the schema.

### 3. Start the backend

Open a terminal in `backend`. Set the database values in that same terminal session.

**Windows Command Prompt:**

```cmd
set DB_URL=jdbc:mysql://localhost:3306/campus_services
set DB_USERNAME=root
set DB_PASSWORD=YOUR_MYSQL_PASSWORD
mvn clean test
mvn spring-boot:run
```

**PowerShell:**

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/campus_services"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
mvn clean test
mvn spring-boot:run
```

The backend runs at `http://localhost:8080`.

### 4. Start the frontend

Open a second terminal:

```bash
cd frontend
npm install
npm run build
npm run dev
```

The frontend runs at `http://localhost:5173`.

When the API is hosted at a different address, set `VITE_API_URL` before building, for example:

```text
VITE_API_URL=https://api.example.com/api
```

For Vite, place that variable in `frontend/.env.local` or provide it in the build environment.

## Local admin account

For local development, the backend seeds this administrator account on first startup:

```text
Email:    admin@campus.local
Password: Admin@12345
```

Override the values with `APP_ADMIN_EMAIL` and `APP_ADMIN_PASSWORD`. The seeder does not overwrite an account that already exists, so changing the environment variables after the first seed does not reset the existing password.

The demo admin seeder and demo event fixtures are disabled when `SPRING_PROFILES_ACTIVE=prod`. Do not use the demo credentials outside local development.

## Tests and quality checks

Run the backend test suite:

```bash
cd backend
mvn clean test
```

Run the frontend production build:

```bash
cd frontend
npm install
npm run build
```

The GitHub Actions workflow runs both checks for pull requests into `main` and pushes to `main` or `feature/**` branches. See [docs/TESTING.md](docs/TESTING.md) for manual end-to-end verification steps.

## API documentation

While the backend is running:

- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- OpenAPI JSON: [http://localhost:8080/api-docs](http://localhost:8080/api-docs)

See [docs/API.md](docs/API.md) for the endpoint reference and [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the design.

## Configuration and production notes

The application reads these environment variables:

| Variable | Purpose | Local default |
|---|---|---|
| `DB_URL` | JDBC connection URL | `jdbc:mysql://localhost:3306/campus_services` |
| `DB_USERNAME` | Database username | `root` |
| `DB_PASSWORD` | Database password | Empty |
| `JWT_SECRET` | JWT signing secret, 32+ characters | Development-only fallback |
| `JWT_EXPIRATION_MS` | Token lifetime in milliseconds | `86400000` |
| `CORS_ALLOWED_ORIGINS` | Comma-separated exact frontend origins | `http://localhost:5173` |
| `SERVER_PORT` | Backend port | `8080` |
| `JPA_DDL_AUTO` | Hibernate schema mode | `update` |
| `APP_ADMIN_EMAIL` | Local seeded admin email | `admin@campus.local` |
| `APP_ADMIN_PASSWORD` | Local seeded admin password | `Admin@12345` |

Before a production deployment:

1. Set `SPRING_PROFILES_ACTIVE=prod`.
2. Supply a unique `JWT_SECRET` of at least 32 characters.
3. Configure database credentials and exact allowed CORS origins.
4. Use managed schema migrations and set `JPA_DDL_AUTO=validate`; do not use automatic schema updates in production.
5. Provision the first administrator through a controlled, secure process. The demo seeder is intentionally disabled in the production profile.
6. Terminate TLS at the hosting platform and use HTTPS.

## Scope and known boundaries

- Document requests are tracked through an administrative status workflow. The application does not issue official certificates or integrate with a college ERP/office system.
- Notifications are in-app notifications; email and SMS delivery are not implemented.
- The project is configured for local development. A public production deployment, managed database, and production migration pipeline have not been configured.
- The repository includes unit tests and CI builds. The manual end-to-end checklist still needs to be run against the developer's local MySQL instance before presenting the application as fully verified.

## License

This project is licensed under the **MIT License**. You may use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the software, subject to the conditions in the license.

See the [LICENSE](LICENSE) file for the full license text.
