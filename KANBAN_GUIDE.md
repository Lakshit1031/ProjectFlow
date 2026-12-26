# ProjectFlow | Local development

## Windows setup

1. Keep your old source folder as a backup. Stop earlier service runs in IntelliJ with the red Stop button. Extract the entire ZIP to a new folder outside OneDrive, for example C:\Projects\Project_Flow. Open the folder containing Start-ProjectFlow.cmd.
2. Install a full JDK 27 and MySQL Server on port 3306. In PowerShell, check both `java -version` and `javac -version` show 27. If Java works only in IntelliJ, put your JDK's bin folder on PATH and reopen PowerShell. Maven downloads on first use via the included wrapper. No separate Node installation is needed to run the bundled app.
3. Back up any existing databases first. In MySQL Workbench connect to your local server, open setup.sql and execute both statements. They leave existing databases in place. Spring uses Hibernate update on startup, which can change the schema. The MySQL account needs schema and data access on people_db and projects_db.
4. Double-click Start-ProjectFlow.cmd or run `.\Start-ProjectFlow.cmd` in PowerShell from this folder. For a non-root database account set `$env:DB_USERNAME = 'your_account'` first and launch from that same shell. Type your MySQL password and JWT keystore password when prompted. Hidden input is normal. The launcher accepts DB_PASSWORD and JWT_KEYSTORE_PASSWORD if already set in this terminal. IntelliJ run configurations do not set them in a separate terminal.
5. If you already have %USERPROFILE%\.projectflow\projectflow.p12, enter that file's existing password. If the file is missing, restore it or enter y to generate a new local key and save the chosen password privately. A new key invalidates old tokens. The launcher reads alias projectflow and uses the matching public certificate for the gateway and Project Service. No private key is bundled.
6. Wait for the Open message. Visit http://127.0.0.1:8080/ and keep this terminal open. Ctrl+C stops the services launched here. Do not start another copy in IntelliJ. Eureka is at http://127.0.0.1:8761/. The launcher runs Maven package with tests skipped, then Eureka, People (8081), Projects (8082) and Gateway (8080). It checks login validation using an empty JSON object, so one 400 during startup is intentional.

## Accounts and API checks

Existing accounts remain in your local MySQL database. Register a new employee with a valid email and a 12 to 64 character password. Sign in again after changing roles. The React interface covers People, Projects and team assignment. No new database tables or account resets are needed for this UI update.

### Try the project workflow

1. Sign in as admin. Under People → Users, change a separate active employee to Manager. Keep another account as an employee. Note the employee ID.
2. Open Projects → New project. Choose an active manager and dates. The admin can inspect the roster with View members.
3. Sign out and sign in as that manager. The dashboard shows projects owned by the manager. Managers may also create their own projects. Select Manage members, enter the employee ID and press Add member. Membership is saved immediately.
4. Sign in as the employee and check Assigned projects. Select Refresh to load changes while signed in. My account shows your own account ID.
5. Search by project name or filter by status. All projects includes on-hold and cancelled items. Status is read-only. The current API supports adding members only. Managers see employee IDs because the user directory is admin-only.

For a brand new local database only, if you need the first admin, register your own account first. Replace the example email with that account, verify its ID, and use MySQL Workbench to grant only that account admin access. Skip this if you already have an administrator.

```sql
USE people_db;
SELECT id, email FROM users WHERE email = 'your-address@example.org';
UPDATE user_roles ur
JOIN users u ON u.id = ur.user_id
JOIN roles r ON r.name = 'ROLE_ADMIN'
SET ur.role_id = r.id
WHERE ur.user_id = 0 AND u.email = 'your-address@example.org';
```

Replace 0 with the verified ID before running UPDATE. Expect one affected row. Sign out and sign back in.

In Postman select the method separately. Use http://127.0.0.1:8080/api/v1 as the base URL.

- POST /auth/login with No Auth and Body > raw > JSON. Supply email and password. Copy the token value only.
- GET /users/me and GET /projects with Authorization > Bearer Token. Paste your token without the word Bearer. Leave the body empty.
- GET /users requires an admin. A 403 for an employee is expected.
- POST /projects accepts name, description, managerId, startDate and endDate (YYYY-MM-DD). Use an admin or the assigned manager.
- PUT /projects/{projectId}/members/{userId} as the assigned manager, with no body. Use a real enabled employee ID. Success returns 204. GET /projects/{projectId}/members lists IDs for the owner or an admin.

## Troubleshooting

- Port busy. Run the commands below in PowerShell. Check which app owns the port before stopping it. A PID can change. Never stop every Java process. Use IntelliJ Stop or Ctrl+C in the original terminal. For an orphaned process use Stop-Process -Id only with the PID you verified.
```powershell
Get-NetTCPConnection -State Listen -LocalPort 8080,8081,8082,8761 -ErrorAction SilentlyContinue |
  ForEach-Object {
    $app = Get-CimInstance Win32_Process -Filter "ProcessId=$($_.OwningProcess)"
    [PSCustomObject]@{Port=$_.LocalPort; PID=$_.OwningProcess; App=$app.CommandLine}
  } | Format-List
```
- Failed to delete target. Stop the app, close IntelliJ and use the fresh extracted copy. This launcher does not run clean. Do not delete source folders or your keystore.
- Startup stopped. Open .run and check the named service log for the first relevant Caused by line. Check credentials and schema names for database errors. Do not share passwords, tokens, keystores or full process command lines.
- Login 401. Use No Auth for login and register. Check the account is enabled. For other calls use a fresh login token. The gateway needs the same public key as Project Service.
- For IntelliJ development, open root pom.xml as Maven with JDK 27. If launching manually, set DB_PASSWORD in both data services, JWT_KEYSTORE_PASSWORD in People, and pass the matching public certificate to both Gateway and Projects as --jwt.public-key=file:///C:/Projects/Project_Flow/.run/public.crt after the launcher has exported it. Start Eureka first. All services bind to local IPv4 only.
- For UI edits use Node 22.12+ in frontend. Run npm ci then npm run dev with the stack running. npm run build replaces the generated gateway static directory. Restart the launcher to repackage. Do not store hand-written files in that generated directory.

## Task management and Kanban (new)

### Upgrade

Stop the previous launcher with Ctrl+C and back up existing MySQL databases.
Extract this full project ZIP into a fresh folder outside OneDrive. Do not place
the ZIP inside the frontend directory. Run Start-ProjectFlow.cmd from the root.
Continue using the same MySQL account, databases and JWT keystore. Hibernate
creates the new project_tasks table in projects_db using ddl-auto=update.
No manual migration is required for this version on a new or matching existing
schema. No additional microservice or port was introduced.

### Test in the frontend

Use the same admin, manager and employee accounts from the previous version.
Open http://127.0.0.1:8080/ after the startup terminal indicates readiness.

1. Admin: ensure the manager has a project and the employee has been added to it
   (the manager adds members). Admin can view all task boards read-only.
2. Manager: Projects → Task board → New task. Enter a title, description,
   select a project member, select a priority, and choose a due date within the
   project's start and end dates. The task appears in To do.
3. Employee: sign in and open the assigned project's Task board. Click Start task,
   then Submit for review. Enter a summary or evidence link. The task moves to
   In review. Employees can only see and update their own assigned tasks.
4. Manager: reopen the board or Refresh. Review the work summary. Click
   Request changes with a reason to move the task back to In progress, or
   Approve to move it to Done.
5. Employee: Refresh to see feedback or completion. Revise and resubmit if
   changes were requested. Completed tasks remain read-only.

Status transitions use buttons (keyboard accessible). The interface updates
the card only after the API confirms success. It displays the latest submission
and review notes; a permanent history, attachments, reassignment and reopening
completed tasks are future features. Project status is still separate from task
status.

### Task endpoints (Postman)

Use the gateway at http://127.0.0.1:8080 with a fresh Bearer JWT.
Replace project ID 1 and task ID 1 with the real IDs from your responses.
Replace employee ID 3 with an existing enabled project member.
Choose dates that fall within your actual project dates.

| Method | Path | Who can use it |
| --- | --- | --- |
| GET | /api/v1/projects/1/tasks | Admin, assigned manager, project employee (own tasks only) |
| POST | /api/v1/projects/1/tasks | Assigned manager |
| PATCH | /api/v1/projects/1/tasks/1/status | Assigned employee or manager, depending on transition |

Create payload (POST):

```json
{
  "title": "Implement login API",
  "description": "Implement and test the authentication endpoint",
  "assigneeId": 3,
  "priority": "HIGH",
  "dueDate": "2027-02-10"
}
```

Expect 201 and a task with TODO status. Copy its returned version (initially 0).
Start as employee (PATCH):

```json
{"status":"IN_PROGRESS","version":0}
```

Get the updated version returned by each successful request. Use that version
for the next PATCH. Submit as employee with IN_REVIEW, version 1 (if that is the
actual returned version), and note "Implemented login and ran tests".
As the manager, request changes with status IN_PROGRESS, current version and
note "Add invalid password test". After resubmission, approve with DONE,
current version, and optional review note.

### Security and expected failures

- A manager cannot manage another manager's project.
- An employee cannot complete a task directly, change another employee's task
  or see tasks outside their own assignment. Admin can read but cannot override
  the approval workflow.
- An assignment must be an existing member with an active employee account.
- Missing evidence summary, missing rejection reason, or invalid dates produce
  HTTP 400. Unauthorized roles or transitions produce HTTP 403. A stale version
  produces HTTP 409; refresh and retry. A missing or invalid token produces 401.

### Backend files added

| File | Responsibility |
| --- | --- |
| model/ProjectTask.java | JPA entity and task state |
| dto/CreateTaskRequest.java | Input validation for new tasks |
| dto/UpdateTaskStatusRequest.java | Desired state, note and optimistic-lock version |
| dto/TaskResponse.java | Safe response containing task data |
| repository/ProjectTaskRepository.java | Database queries scoped to project and assignee |
| service/TaskService.java | Service interface |
| service/impl/TaskServiceImpl.java | Business logic, authorization, transitions and transactions |
| controller/TaskController.java | REST endpoints |
| exception/ProjectExceptionHandler.java | Validation and conflict messages |
| frontend/src/TaskBoard.jsx | Four-column board and task dialogs |

Both gateway and Project Service SecurityConfig classes include task endpoints.
The gateway forwards requests to Project Service using its existing Eureka
registration. Project Service uses the existing PeopleClient for current-account
and employee-eligibility checks. @Version protects against lost updates and
the service compares the client version before saving.

