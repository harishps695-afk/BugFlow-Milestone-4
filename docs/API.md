# BugFlow API reference

Base URL: `http://localhost:8080/api`

## Authentication
`POST /auth/login` – JSON `{ "email": "...", "password": "..." }`; returns JWT and user profile.  
`GET /auth/me` – returns current authenticated profile.

## Issues
- `GET /issues` – list issues (newest first)
- `POST /issues` – create `{title, description, priority, severity, assigneeEmail, sprintName}`
- `GET /issues/{id}` – issue details
- `PATCH /issues/{id}` – update title, description, priority, severity, assigneeEmail, sprintName, or status
- `DELETE /issues/{id}` – delete issue
- `GET /issues/{id}/comments` – list comments
- `POST /issues/{id}/comments` – create `{message}`

Statuses: `OPEN`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`.  
Priorities/severities: `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`.

## Sprints
- `GET /sprints`
- `POST /sprints` – `{name, startDate?, endDate?}` (dates use `YYYY-MM-DD`)

## Reports and utilities
- `GET /reports/summary`
- `GET /reports/monthly`
- `GET /health`
- `POST /predictions/severity` – `{title, description}`

All routes except login and health require a Bearer token.

## Attachments
- `GET /issues/{id}/attachments` – list issue attachments
- `POST /issues/{id}/attachments` – multipart form field `file`, max 5 MB
- `GET /issues/{id}/attachments/{attachmentId}` – download attachment

Uploads are stored under the configured local upload directory with generated storage names. Configure private persistent storage and malware scanning before production use.
