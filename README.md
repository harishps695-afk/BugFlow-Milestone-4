# BugFlow – Milestone 4
A runnable, integrated defect-tracking application built with React, Spring Boot, H2, and a Python FastAPI severity-prediction service.

## Included
- JWT login and role-based access: `ADMIN`, `PROJECT_MANAGER`, `DEVELOPER`, `TESTER`
- Issue creation, assignment, status/priority updates, comments, attachments (5 MB API upload), and sprint management
- Dashboard analytics: issue totals, open/resolved counts, bug-fix rate, average resolution time, monthly activity
- ML severity prediction service (TF-IDF + Logistic Regression when a trained model is available; safe heuristic fallback otherwise)
- Health endpoints, validation, CORS configuration, API documentation, and starter tests
- H2 file database for local persistence; no external database required

## Requirements
- Java 17+
- Maven 3.9+
- Node.js 18+
- Python 3.10+

## Run locally (three terminals)

### 1. Backend
```bash
cd backend
mvn spring-boot:run
```
API: http://localhost:8080  
H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:file:./data/bugflow`, user `sa`, blank password)

### 2. ML service
```bash
cd ml-service
python -m venv .venv
# Windows:
.venv\Scripts\activate
# macOS/Linux:
source .venv/bin/activate
pip install -r requirements.txt
uvicorn app:app --reload --port 8000
```
ML API: http://localhost:8000/docs

### 3. Frontend
```bash
cd frontend
npm install
npm run dev
```
Open http://localhost:5173

## Demo accounts
The backend seeds these accounts on first start. Password for all: `BugFlow@123`
- `admin@bugflow.dev` – ADMIN
- `manager@bugflow.dev` – PROJECT_MANAGER
- `developer@bugflow.dev` – DEVELOPER
- `tester@bugflow.dev` – TESTER

Change demo passwords and the JWT secret before any public deployment.

## Configuration
Backend environment variables:
- `JWT_SECRET` – use a long random secret (default is development-only)
- `CORS_ORIGINS` – comma-separated frontend origins (default `http://localhost:5173`)
- `ML_SERVICE_URL` – default `http://localhost:8000`

Frontend environment:
- Copy `.env.example` to `.env` if you need to override `VITE_API_URL`.

## Main API routes
- `POST /api/auth/login`
- `GET /api/auth/me`
- `GET/POST /api/issues`
- `GET/PATCH/DELETE /api/issues/{id}`
- `POST /api/issues/{id}/comments`\n- `GET/POST /api/issues/{id}/attachments` and `GET /api/issues/{id}/attachments/{attachmentId}`
- `GET/POST /api/sprints`
- `GET /api/reports/summary`
- `GET /api/reports/monthly`
- `GET /api/health`
- `POST /api/predictions/severity` (backend proxy to ML service)

All protected routes require `Authorization: Bearer <token>`.

## Milestone 4 verification
```bash
cd backend
mvn test
```
ML service tests:
```bash
cd ml-service
pip install -r requirements.txt
pytest
```

## Deployment notes
- Configure a production database (PostgreSQL recommended), secret manager-backed JWT secret, HTTPS, restricted CORS, and persistent attachment storage.
- Do not expose the H2 console in production.
- Configure reverse proxy / TLS and run services under non-root accounts.
- The bundled H2 setup and demo credentials are for local demonstration only.
