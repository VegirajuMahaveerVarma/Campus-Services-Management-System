# Testing and verification guide

This document separates automated checks from the manual browser/database checks needed before a presentation or release.

## Automated checks

Run from the repository root:

**Backend**

```bash
cd backend
mvn clean test
```

**Frontend**

```bash
cd frontend
npm install
npm run build
```

The backend test suite uses JUnit 5 and Mockito to test authentication, complaint workflows, event registration rules, student service requests, and safe event/notice updates. GitHub Actions runs the backend tests and frontend production build on feature-branch pushes and pull requests targeting `main`.

## Local end-to-end checklist

Start MySQL, the backend, and the frontend as described in the root README. Keep one student account and the local demo admin account available. Use a future event date when testing registration.

### Student account and profile
- [ ] Register a new student with a unique email and roll number.
- [ ] Confirm that the email is stored in lowercase and the roll number in uppercase.
- [ ] Sign out and sign back in.
- [ ] View and update the profile.
- [ ] Try submitting a blank name or values longer than the supported field limits; the UI/API should reject them clearly.

### Complaints
- [ ] Submit a complaint as a student.
- [ ] Confirm it appears in the student's complaint list and in the admin complaint list.
- [ ] Sign in as admin and change its status.
- [ ] Confirm the student can see the updated status and receives an in-app notification.
- [ ] Try an invalid status and confirm the API returns a validation error.

### Document/service requests
- [ ] Submit a document request as a student.
- [ ] Confirm it appears in the student's request history and the admin request queue.
- [ ] As admin, move it to `IN_REVIEW`, then to `APPROVED` or `REJECTED`, and add a note.
- [ ] Confirm the student sees the new status and office note.
- [ ] Confirm the student cannot access the admin request endpoint.

### Events and registrations
- [ ] Create an event with a future date as admin.
- [ ] Confirm it appears in the student event list.
- [ ] Register as a student using a valid phone number.
- [ ] Confirm the student's own registration state is shown.
- [ ] Confirm the admin attendee list shows the profile-derived name, email, and roll number.
- [ ] Try registering again for the same event; duplicate registration must be rejected.
- [ ] Try registering for a past event; registration must be rejected.
- [ ] Delete a test event and confirm its registrations are removed.

### Notices and notifications
- [ ] Publish a notice as admin and confirm students can view it.
- [ ] Confirm a new-notice in-app notification is created.
- [ ] Mark one notification as read, then mark all remaining notifications as read.
- [ ] Confirm a user cannot mark another user's notification as read.

### Authorization and errors
- [ ] Open an authenticated page, then test an expired/invalid JWT. The frontend should return to the login screen after a 401 response.
- [ ] Call an admin endpoint using a student token; the API should return 403.
- [ ] Call a protected endpoint without a token; the API should return 401.
- [ ] Request a nonexistent event, notice, complaint, or service request where supported; the API should return 404.
- [ ] Submit invalid JSON or a missing required field; the API should return 400.
- [ ] Attempt duplicate account/event-registration data; the API should reject the conflict.

## Database spot checks

Use MySQL Workbench or the MySQL CLI to verify persistence:

```sql
USE campus_services;

SELECT id, email, role, enabled FROM users;
SELECT id, full_name, roll_number, department FROM students;
SELECT id, title, status, created_at FROM complaints ORDER BY created_at DESC;
SELECT id, service_type, status, created_at FROM student_service_requests ORDER BY created_at DESC;
SELECT id, title, event_date FROM events ORDER BY event_date;
SELECT id, event_id, email, roll_number FROM event_registrations ORDER BY registered_at DESC;
SELECT id, title, type, is_read FROM notifications ORDER BY created_at DESC;
```

## Release acceptance

A release candidate should meet all of the following:
- [ ] GitHub Actions backend job passes.
- [ ] GitHub Actions frontend job passes.
- [ ] The manual workflows above have been exercised against the local MySQL database.
- [ ] No real credentials, database passwords, or production JWT secrets are committed.
- [ ] README, API reference, and architecture notes match the current implementation.
- [ ] Production deployment and migrations are treated as separate work; they are not configured by this repository yet.
