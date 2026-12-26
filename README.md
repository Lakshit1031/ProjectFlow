# ProjectFlow — full local development edition

Spring Boot microservices, Eureka, JWT, MySQL, React. This edition extends the tested Kanban build without deleting or replacing any of your existing database records.

## Upgrade from ProjectFlow Kanban (Windows)

1. Stop the existing ProjectFlow launcher using Ctrl+C. Stop any separately running IntelliJ instances.
2. Keep the previous folder untouched and **export existing people_db and projects_db using MySQL Workbench**.
3. Extract the ZIP into a **new directory** outside OneDrive (e.g. C:\Projects\ProjectFlow_Complete). Open the inner Project_Flow folder containing Start-ProjectFlow.cmd.
4. In MySQL Workbench, connect to the same MySQL server and execute setup.sql. It uses CREATE DATABASE IF NOT EXISTS for all three schemas; no tables are dropped. Only resource_db is new. Use the same MySQL account; ensure it has schema access to resource_db.
5. Open PowerShell in the extracted Project_Flow folder. Use the same JDK 27 configuration that ran the previous Kanban version, and run:

       .\Start-ProjectFlow.cmd

   Enter the same MySQL and JWT keystore passwords. Do not regenerate the existing %USERPROFILE%\.projectflow\projectflow.p12 key. If a custom DB user was previously used, set $env:DB_USERNAME before starting.
6. Wait for the Open message, then go to http://127.0.0.1:8080/. Eureka: http://127.0.0.1:8761/. Keep the launcher open. Ctrl+C stops its five applications.
7. Existing accounts, projects, teams and tasks remain in people_db and projects_db. Hibernate update creates the three resource tables. Verify your backed-up data before deleting any old directory.

## Services

| Application | Port | Database |
| --- | --- | --- |
| Eureka | 8761 | none |
| Gateway and bundled React UI | 8080 | none |
| People Service | 8081 | people_db |
| Project Service | 8082 | projects_db |
| Resource Service | 8083 | resource_db |

### Quick acceptance test
- Admin: People → Employees; configure one employee's hourly rate, weekly capacity and skills.
- Manager: Projects → Resources & budget → Overview → Allocate budget (e.g. 100000 INR).
- Estimates → Add estimate (manual item: quantity × unit rate).
- Suggestions: enter a skill and estimated hours. Choose an active employee, add them to the team, or save a labor estimate at their current profile rate. Nominal weekly capacity is not a live availability calendar.
- Employee: Projects → Resources & budget → Expenses → New expense. Enter amount and justification. Pending requests do not deduct funds.
- Manager: Expenses → Reject expense with a reason. Remaining amount must stay unchanged. Employee submits another expense; manager approves it. Remaining amount falls once by the approved amount. Approvals exceeding the remaining budget are blocked.
- Review task progress and cost totals in Overview. Export CSV. Notifications shows current tasks requiring attention and expense decisions; it is a live view, not a historical notice store or an email/push delivery service.
- Test the existing task board again. Employee task visibility and manager review rules remain unchanged.

Admin may view resource summaries, estimates, and expenses; manager manages only owned projects; employees see their own expenses and task progress plus aggregate project budget. Employee pay rates and individual labor estimates are not exposed to ordinary employees through this service. Estimates do not automatically authorize spending. Approved expenditure totals come from expense requests, not timesheets. All monetary values are INR. Managers can change project status; completing requires at least one task and all tasks approved. Reopen a completed or cancelled project before creating more tasks. Task completion progress is derived from actual tasks.

## Resource API

Use Bearer authentication via the gateway. Prefix: /api/v1/resources/projects/{projectId}

| Method | Relative path | Access |
|---|---|---|
| GET | (prefix) | project owner, admin, assigned employee |
| PUT | /budget | owner, body {amount} |
| POST | /estimates | owner, body {title,category,quantity,unitRate,employeeId} |
| DELETE | /estimates/{id} | owner |
| GET | /suggestions?skill=Java&hours=40 | owner |
| POST | /expenses | assigned employee, body {title,category,amount,justification} |
| PATCH | /expenses/{id} | owner, body {status:"APPROVED" or "REJECTED",note} |

Categories: LABOR, SOFTWARE, EQUIPMENT, TRAVEL, OTHER. Use employeeId only for LABOR and omit unitRate to use the server-side profile rate. Review rejection requires a nonblank note. A project budget must exist before expense creation. Approved requests cannot be changed. A per-budget database write lock serializes approvals and budget edits. Only resource-service owns resource_db.

Project status: PATCH /api/v1/projects/{projectId}/status with {status:"IN_PROGRESS"} (assigned manager). Valid statuses: PLANNED, IN_PROGRESS, ON_HOLD, COMPLETED, CANCELLED.

For earlier endpoints and IntelliJ troubleshooting, see KANBAN_GUIDE.md (historical; ignore its four-service startup description). For IntelliJ, give resource-service DB_PASSWORD and the same exported JWT public certificate as project-service. To rebuild UI, Node 22.12+, run npm ci and npm run build inside frontend, then restart/repackage the gateway.

## Optional Docker and CI

The normal Windows launcher is recommended for your existing data. The included compose.yaml creates a **separate** MySQL volume for a fresh local stack; it does not automatically import your Windows databases. Never run docker compose down --volumes against data you want to keep. Do not expose local services to the public internet directly.

Prerequisites: Docker with Compose, full JDK 27 and access to Maven/Node/image repositories. Copy .env.example to .env; fill all three passwords with distinct values. Choose a fresh signing key for this independent Docker environment. Use your local shell's syntax to set JWT_KEYSTORE_PASSWORD to the same value in .env. On Linux set PF_UID and PF_GID in .env to your id -u and id -g so the container can read the owner-only private key. On Windows, Docker Desktop file sharing must permit the bind mount.

Example Bash setup (fresh Docker only):

    mkdir -p .docker-keys
    keytool -genkeypair -alias projectflow -keyalg RSA -keysize 3072 -validity 3650 -storetype PKCS12 -keystore .docker-keys/projectflow.p12 -storepass:env JWT_KEYSTORE_PASSWORD -dname CN=ProjectFlow-Docker
    keytool -exportcert -alias projectflow -keystore .docker-keys/projectflow.p12 -storepass:env JWT_KEYSTORE_PASSWORD -file .docker-keys/public.crt
    chmod 600 .docker-keys/projectflow.p12
    chmod 644 .docker-keys/public.crt
    docker compose up --build -d

Use http://127.0.0.1:8080/. Run docker compose logs -f to check startup. docker compose down stops containers without deleting the DB volume. Follow the historical guide's one-time admin bootstrap only for this fresh DB (inside container via mysql CLI). The .github/workflows/ci.yml builds an isolated stack and exercises integration tests with synthetic data; it is a CI template, not an executed deployment. Docker and full Maven/JDK 27 validation require your actual toolchain.

## Verification

See TEST_RESULTS.md for precisely what was run. Tests in tests/ are designed for a fresh test database seeded with synthetic accounts, **not** your existing data.
