# Architecture

## System overview

The application uses a layered architecture. The browser communicates with Spring Boot over JSON/HTTP. Controllers validate and route requests, services apply business rules, repositories persist data through JPA, and MySQL stores the application records.

```text
React + TypeScript + Axios
          |
       REST / JSON
          |
 Spring Security + JWT filter
          |
 Spring Boot controllers
          |
      Service layer
          |
 Spring Data JPA repositories
          |
         MySQL
```

## Main modules

### Frontend
- `Phase2App.tsx` contains login/registration, application navigation, dashboard, complaint, event, notice, notification, profile, and student screens.
- `components/StudentServices.tsx` implements the student document-request workflow.
- `components/AdminServiceRequests.tsx` implements administrative review and status updates.
- `services/api.ts` centralizes Axios configuration, JWT request headers, and expired-session handling.
- `styles.css` contains the shared responsive design system and typography.

### Backend
- `controller`: HTTP routes and access annotations.
- `dto`: request/response contracts and validation rules.
- `service`: business logic and transaction boundaries.
- `repository`: Spring Data JPA queries.
- `entity`: persisted domain models.
- `security`: JWT creation/validation, request filtering, role checks, and CORS.
- `exception`: consistent API error responses.
- `config`: local-only admin and demo-event seeders.

## Data relationships

```text
User 1 -------- 1 Student
Student 1 ----- * Complaint
User 1 -------- * StudentServiceRequest
User 1 -------- * Notification
Event 1 ------- * EventRegistration
```

A student profile is associated with a user account. Complaints point to the student's profile. Service requests and notifications belong to the authenticated user. Event registrations reference an event and store a snapshot of the student's account details at registration time.

## Important workflows

### Authentication and authorization
1. A student registers. The backend normalizes their email and roll number and stores a BCrypt password hash.
2. Login verifies the password and issues a signed JWT.
3. The frontend attaches the JWT to API requests.
4. The JWT filter verifies the token and loads the current user and role from the database.
5. Disabled accounts are denied authentication. Admin routes require the `ADMIN` role, while student-specific routes require `STUDENT`.

### Complaints
1. A student submits a complaint.
2. The backend resolves the student from the authenticated email instead of trusting a client-supplied student ID.
3. The complaint is stored with `OPEN` status and administrators receive in-app notification.
4. An administrator changes the status. The student receives an in-app update.

### Document/service requests
1. The authenticated student submits a service type and optional details.
2. The backend stores the request under that user's account and notifies administrators.
3. An administrator changes the status and can add an office note.
4. The student can view the current status and note in their request history.

This workflow tracks requests; it does not generate certificates or connect to a college office/ERP system.

### Event registration
1. The student chooses an upcoming event and submits a contact phone number.
2. The backend derives full name, email, and roll number from the authenticated profile.
3. Duplicate registrations for the same event and registrations for past events are rejected.
4. Administrators can view the attendee list. Deleting an event also removes its registrations.

### Notifications
Notifications are stored per user. A user can list, count, and mark only their own notifications as read.

## Security controls

- Passwords are hashed with BCrypt and are never returned in JSON.
- JWTs are signed and validated by the backend.
- Roles are loaded from the current database record for each authenticated request rather than trusted from client input.
- Disabled accounts cannot obtain or use access tokens.
- Admin endpoints are restricted by Spring Security and method-level authorization.
- CORS uses an exact, environment-configurable allowlist.
- Request DTOs and entity-backed inputs have validation and length limits.
- Validation and integrity failures return controlled HTTP error responses.

## Configuration and deployment boundary

The default configuration is intended for local development: local MySQL, a development JWT secret, the local admin seeder, demo events, and Hibernate schema update.

For production, use the `prod` profile, set a unique `JWT_SECRET`, configure exact `CORS_ALLOWED_ORIGINS`, use managed database credentials, provision an administrator through a controlled process, and set `JPA_DDL_AUTO=validate` after introducing a migration tool. Production hosting and schema migrations are not part of the current repository configuration.
