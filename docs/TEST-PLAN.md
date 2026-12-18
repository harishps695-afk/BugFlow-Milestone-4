# Milestone 4 – Test and validation plan

## Integration testing
1. Sign in using each seeded role.
2. Create an issue and confirm it appears in the tracker and dashboard.
3. Change issue status and verify summary metrics update.
4. Add a comment and verify the comment endpoint returns it.
5. Create a sprint and confirm it appears in sprint management.
6. Verify frontend-to-backend and backend-to-ML communication.\n7. Upload a file up to 5 MB, list it and download it; confirm oversized files are rejected.

## Performance testing
- Use browser Network tools or Apache JMeter to record p50/p95 API response times.
- Test list and report endpoints with representative issue volumes.
- Inspect SQL query plans and add indexes for frequently filtered columns as usage grows.
- Suggested acceptance target for local demo: API reads under 500 ms with 1,000 issues on a developer machine (measure; do not assume).

## Security testing
- Verify requests without a token receive HTTP 401.
- Verify invalid/expired JWTs are rejected.
- Verify BCrypt password hashes are stored, not plaintext passwords.
- Try SQL metacharacters in title/search-like input; confirm persistence uses parameterized JPA queries.
- Verify field validation and maximum lengths.
- Production hardening still required: enforce role-specific permissions, rate limiting, CSRF strategy if cookie auth is introduced, secure headers, HTTPS, secret rotation, and upload scanning/storage controls.

## Usability and UAT
- Test dashboard, issue list, create issue, status changes, comments and sprint views at desktop and mobile widths.
- Test empty states, validation errors, refresh and expired-session behavior.
- Collect feedback from Admin, Project Manager, Developer and Tester.

## Reporting
- Confirm total, open, in-progress, resolved, bug-fix rate and average resolution time.
- Verify monthly created/resolved chart against source issues.
- Run `mvn test` and `pytest`.

## Release checklist
- Replace demo credentials and JWT secret.
- Use PostgreSQL or another production database.
- Configure HTTPS, restricted CORS, backups and monitoring.
- Configure durable file storage before enabling real attachments.
- Build frontend with `npm run build`.
- Record a demo walkthrough and attach measured test evidence.
