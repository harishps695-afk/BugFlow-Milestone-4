# Deployment guide

## Local release build
- Backend: `cd backend && mvn clean package`
- Frontend: `cd frontend && npm ci && npm run build`
- ML service: install `ml-service/requirements.txt`; optionally run `python train.py` to create the TF-IDF/logistic-regression model artifact.

## Production topology
Deploy the React static build behind an HTTPS reverse proxy. Run the Spring Boot API and FastAPI model service as separate processes/containers on a private network. Use PostgreSQL for persistence and object storage for attachments.

## Required production changes
- Set a high-entropy `JWT_SECRET` through a secret manager.
- Replace demo accounts/passwords and add account lifecycle/password reset.
- Set `CORS_ORIGINS` to the exact trusted frontend origin(s).
- Disable H2 console and use production datasource credentials.
- Add role/ownership authorization policies, audit logging, rate limiting and security headers.
- Configure TLS, backups, health monitoring and log retention.
- Add file upload size/type validation, malware scanning and private object storage before enabling attachments.
