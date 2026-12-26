# ProjectFlow complete edition — verification

## Passed in the isolated development environment

- React/Vite production build, including the generated static gateway assets.
- All changed Java application sources compiled against the prior project's Spring dependencies using Java 21 compiler; Windows source launcher compiled as well. Existing Java 27 POM settings retained.
- Five applications running together with Eureka registration and separate temporary H2 databases (MySQL compatibility mode), using a test signing key.
- 51 reported HTTP outcomes in the project/People/Kanban regression suite, including successful registration and login, project creation, membership, task creation and complete employee/manager review cycle. Expected 400, 401, 403, 409 and 204 outcomes asserted.
- Project status: nonowner denied, incomplete project cannot be marked complete, all approved tasks permit completion, creating more tasks in completed project blocked, manager can reopen.
- 43 reported HTTP outcomes in the Resource Service regression suite: role/ownership checks, skill-based suggestion, employee profile rate, manual and labor estimates, estimate deletion, expense submission, rejection reason, approval, budget reduction, over-budget denial and duplicate-approval denial.
- Two simultaneous competing expense approvals: only one succeeded; the other returned 409. Final remaining budget matched approved total.
- Maven POM XML and Docker/CI YAML parsed; static asset references and ZIP integrity checked before delivery.

- Chromium/Playwright browser checks passed: manager viewed estimates, created an estimate, viewed skill suggestions, employee submitted an expense, manager approved it, overview budget updated, CSV download succeeded, employee saw approval notification, 390px viewport had no horizontal overflow, and no uncaught frontend errors were observed.

## Local confirmation still needed
- Full Maven reactor using JDK 27 with online dependency resolution, actual MySQL schema and the Windows launcher with your existing local database/keys. The current sandbox had Java 21 and previously available dependency jars, so it did not reproduce your Maven/MySQL installation.
- Compose and GitHub Actions workflow included, but Docker and the hosted pipeline were not run in this environment.
- Back up and use the same MySQL databases as in the older project. The test data used for verification is not included in the application database or setup.sql.
