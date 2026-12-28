# REST API

Base URL: `http://localhost:8080/api`

## Authentication

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/auth/register` | Public | Register a student |
| POST | `/auth/login` | Public | Login and receive JWT |

Send the returned token as `Authorization: Bearer <token>`.

## Student

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| GET | `/students/profile` | Student | View own profile |
| PUT | `/students/profile` | Student | Update own profile |
| POST | `/complaints` | Student | Create complaint |
| GET | `/complaints/my` | Student | View own complaints |
| POST | `/service-requests` | Student | Submit a document/service request |
| GET | `/service-requests/my` | Student | View your service-request history |
| GET | `/events` | Authenticated | View events |
| POST | `/events/{eventId}/registrations` | Student | Register the signed-in student for an event |
| GET | `/events/my-registrations` | Student | View your event registrations |
| GET | `/notices` | Authenticated | View active notices |
| GET | `/notifications` | Authenticated | View personal notifications |
| GET | `/notifications/unread-count` | Authenticated | Get unread notification count |
| PUT | `/notifications/{id}/read` | Authenticated | Mark one notification as read |
| PUT | `/notifications/read-all` | Authenticated | Mark all notifications as read |

### Student service request fields

The student submits a `serviceType` and optional `details`. The backend associates the request with the authenticated student's account; the client cannot submit a request on behalf of another user.

Supported request statuses are `SUBMITTED`, `IN_REVIEW`, `APPROVED`, `REJECTED`, and `COMPLETED`.

### Event registration fields

Students provide:

- Full name
- Gmail address
- Phone number
- Roll number

The backend prevents duplicate registration for the same event by Gmail address or roll number.

## Admin

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| GET | `/students` | Admin | List students |
| GET | `/complaints` | Admin | List all complaints |
| PUT | `/complaints/{id}/status` | Admin | Update complaint status |
| GET | `/admin/service-requests` | Admin | Review all student service requests |
| PUT | `/admin/service-requests/{id}/status` | Admin | Update request status and add an admin note |
| GET | `/admin/analytics` | Admin | Get operational dashboard metrics |
| POST | `/admin/events` | Admin | Create event |
| PUT | `/admin/events/{id}` | Admin | Update event |
| DELETE | `/admin/events/{id}` | Admin | Delete event |
| GET | `/events/{eventId}/registrations` | Admin | View event registrations |
| POST | `/admin/notices` | Admin | Publish notice |
| PUT | `/admin/notices/{id}` | Admin | Update notice |
| DELETE | `/admin/notices/{id}` | Admin | Delete notice |

## Notifications

Notifications are generated for relevant campus activity, including new complaints, complaint status changes, new student document requests, and service-request status changes. An optional admin note is included in the student's update notification. Each notification belongs to a user and can be independently marked as read.

## Error handling

The backend uses centralized exception handling so API failures return consistent HTTP responses instead of leaking implementation details.

## API documentation

Swagger UI is available at `/swagger-ui.html` when the backend is running.
OpenAPI JSON is available at `/api-docs`.
