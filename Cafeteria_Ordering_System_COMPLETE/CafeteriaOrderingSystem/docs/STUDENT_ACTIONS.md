# Student Action Plan — Cafeteria Ordering System

This project is a working academic prototype, not a guaranteed full-mark submission. Complete the checks below and keep evidence of the real results.

## 1. Run the project with Maven

Requirements: JDK 17 or newer and Apache Maven 3.9 or newer.

### Windows setup

1. Install JDK 17+ and verify in Command Prompt: `java -version`.
2. Download the **Binary zip archive** of Apache Maven 3.9+ from the official Apache Maven download page and extract it, for example to `C:\\apache-maven`.
3. Add the Maven `bin` folder (for example `C:\\apache-maven\\bin`) to the Windows `Path` environment variable.
4. Close and reopen Command Prompt, then verify: `mvn -version`.
5. Extract this project ZIP. Open Command Prompt in the folder containing `pom.xml`.

### Run tests and build

```bash
mvn clean test
mvn clean verify
mvn package
java -jar target/cafeteria-ordering-system-1.0.0.jar
```

The first Maven run needs internet access to download JUnit, SQLite JDBC, JaCoCo, and Maven plugins. Do not close the terminal before the build finishes.

## 2. Collect real test evidence

After `mvn clean verify` succeeds, save:

- `target/surefire-reports/` — JUnit test results.
- `target/site/jacoco/index.html` — JaCoCo coverage report.
- The XML report `target/site/jacoco/jacoco.xml` if the team needs to include exact values in the PDF.
- A screenshot of the successful Maven build output.
- Screenshots showing the desktop app, customer flow, and admin flow.

Open `target/site/jacoco/index.html`. Record the actual instruction, branch, line, method, and class coverage shown there. Inspect the `CafeteriaService` row separately because it contains the core requirement logic, and also report the overall project result if requested. Never invent or estimate a coverage percentage. If any tests fail, fix the cause and rerun the tests before reporting results. A high instruction percentage does not automatically mean full branch coverage.

## 3. Manual demonstration checklist

Use the demo customer `sara@mail.com` / `Pass@123` and demo admin `admin@mail.com` / `Admin@123`.

- Register a new customer, close the app, reopen it, and verify the account can log in.
- Browse/search the menu; verify sold-out and inactive items cannot be ordered.
- Add items, update quantities, remove an item, and check the subtotal.
- Place a Pickup and a Dine-in order; verify the order appears in history.
- Cancel a pending order and verify stock is restored.
- Process a payment with an insufficient amount, then with a sufficient amount.
- As admin, add a menu item, update stock, deactivate an item, and update an order through PREPARING, READY, and COMPLETED.
- As customer, rate a completed order once; verify a second rating is rejected.
- Apply SAVE10 with eligible and ineligible subtotals.
- Change a password, restart the app, and verify the new password works.
- Generate the sales report for a valid period and try an invalid period.

Record the actual output for every test you execute. The expected output in the report is not evidence that the test passed.

## 4. GitHub submission

1. Create a private GitHub repository for the team.
2. Add all team members as collaborators.
3. Upload the complete project folder, including `pom.xml`, `src/`, `docs/`, and README.
4. Do not upload `target/`, the generated database, or passwords belonging to real accounts.
5. Commit regularly with meaningful messages and confirm that the repository opens for the instructor/team.

## 5. Final PDF and presentation

The course brief requires 20 BDD/Gherkin requirements; Equivalent Partitioning and Boundary Value Analysis cases for each requirement; JUnit statement and branch coverage tests for each function; a reported code-coverage percentage; GitHub hosting; and a PDF containing the requirements and test cases. The presentation is also graded on demonstration/time management and code design/quality.

Before submission, ensure the final PDF contains the actual executed outputs and pass/fail results, not blank placeholders. Prepare a short demo in this order: register/login → browse/cart → checkout → order history/payment → admin actions → rating/report. Keep a backup ZIP and database copy.

## Current known limitations to check

- Payment is simulated; there is no real payment gateway.
- The current cancellation-window clock is a demo fixture and should be validated against the requirement before presenting it as elapsed real time.
- The SQLite database stores users, menu items, and orders. Passwords are stored as PBKDF2 hashes. The active cart is session-only.
- JUnit and JaCoCo must be run on a machine with Maven and dependency access before any coverage result is stated.
