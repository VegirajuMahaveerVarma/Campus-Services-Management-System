# REST API reference

Base URL: `http://localhost:8080/api`

All endpoints require a valid JWT unless the access column says Public. Send the token in the request header:

```http
Authorization: Bearer <token>
```

## Authentication

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/auth/register` | Public | Register a student account and profile |
| POST | `/auth/login` | Public | Sign in and receive a JWT |

Registration accepts `email`, `password`, `fullName`, `rollNumber`, and optional `department`, `year`, and `phone`. Passwords must be at least 8 characters. Email addresses and roll numbers are normalized before they are stored.

## Student endpoints

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| GET | `/students/profile` | Student | View the signed-in student's profile |
| PUT | `/students/profile` | Student | Update name, department, year, and phone |
| POST | `/complaints` | Student | Submit a complaint |
| GET | `/complaints/my` | Student | View own complaints |
| POST | `/service-requests` | Student | Submit a document/service request |
| GET | `/service-requests/my` | Student | View own service-request history |
| GET | `/events` | Authenticated | Browse campus events |
| POST | `/events/{eventId}/registrations` | Student | Register for an upcoming event |
| GET | `/events/my-registrations` | Student | View own event registrations |
| GET | `/notices` | Authenticated | View active notices |
| GET | `/notifications` | Authenticated | View personal notifications |
| GET | `/notifications/unread-count` | Authenticated | Get unread notification count |
| PUT | `/notifications/{id}/read` | Authenticated | Mark one owned notification as read |
| PUT | `/notifications/read-all` | Authenticated | Mark all owned notifications as read |

### Complaint request

```json
{
  "title": "Wi-Fi is unavailable in the library",
  "description": "The library network has been unavailable since this morning.",
  "category": "IT"
}
```

Complaint statuses: `OPEN`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`.

### Student service request

```json
{
  "serviceType": "Bonafide Certificate",
  "details": "Required for a scholarship application."
}
```

The backend associates the request with the authenticated account; a client cannot choose another student's identity.

Supported statuses: `SUBMITTED`, `IN_REVIEW`, `APPROVED`, `REJECTED`, `COMPLETED`. An administrator can add an optional note that is also included in the student's in-app update notification.

### Event registration

```json
{
  "phone": "9876543210"
}
```

Only the phone number is submitted. The student's name, email, and roll number are derived by the backend from the authenticated student profile. Registration is rejected for past events and duplicate registrations for the same event.

## Admin endpoints

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| GET | `/students` | Admin | List student profiles |
| GET | `/complaints` | Admin | List complaints |
| PUT | `/complaints/{id}/status` | Admin | Update complaint status |
| GET | `/admin/service-requests` | Admin | Review all service requests |
| PUT | `/admin/service-requests/{id}/status` | Admin | Update request status and add a note |
| GET | `/admin/analytics` | Admin | View operational metrics |
| POST | `/admin/events` | Admin | Create an event |
| PUT | `/admin/events/{id}` | Admin | Update an existing event |
| DELETE | `/admin/events/{id}` | Admin | Delete an event and its registrations |
| GET | `/events/{eventId}/registrations` | Admin | View attendees for an event |
| POST | `/admin/notices` | Admin | Publish a notice |
| PUT | `/admin/notices/{id}` | Admin | Update an existing notice |
| DELETE | `/admin/notices/{id}` | Admin | Delete a notice |

Updates to event and notice IDs must refer to existing records. A missing ID returns 404 rather than creating a new record.

## Notifications

Notifications are created for new complaints, complaint status changes, new service requests, service-request updates, event registrations, and newly published events/notices. Notifications are private to the owning account.

## Validation and error responses

The API validates required values and field lengths. Typical responses:

| HTTP status | Meaning |
|---|---|
| 400 | Invalid request body or validation failure |
| 401 | Missing, expired, or invalid authentication |
| 403 | Authenticated user lacks the required role |
| 404 | Requested record does not exist or is not owned by the caller |
| 409 | Database uniqueness or integrity conflict |
| 500 | Unexpected server error |

Error response shape:

```json
{
  "timestamp": "2026-12-28T12:00:00Z",
  "status": 400,
  "message": "title: must not be blank",
  "path": "/api/complaints"
}
```

The response does not include internal exception details.

## Interactive API documentation

When the backend is running:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/api-docs`
