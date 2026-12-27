# Cafeteria Ordering System

Java 17+ desktop application for the SE430 Software Testing Project.

## Project contents

- `src/main/java/` — Swing application, service layer, and SQLite database layer.
- `src/test/java/` — JUnit 5 automated tests.
- `pom.xml` — Maven build, test, executable JAR, and JaCoCo configuration.
- `docs/` — project status, known limitations, and student submission notes.

## Build and run (Windows)

Requirements: JDK 17+ and Maven 3.9+.

From the folder containing `pom.xml`, run:

```bat
mvn clean verify
mvn package
java -jar target/cafeteria-ordering-system-1.0.0.jar
```

The first Maven run needs internet access to download dependencies. The application creates its SQLite database in the working directory on first launch.

## Demo accounts

- Customer: `sara@mail.com` / `Pass@123`
- Admin: `admin@mail.com` / `Admin@123`

These are demonstration credentials only. Do not use real passwords.

## Latest test evidence supplied from the project run

The latest successful `mvn clean verify` output reported 47 tests, with 0 failures, 0 errors, and 0 skipped:

- `CafeteriaAdvancedTest`: 14
- `CafeteriaCoverageTest`: 13
- `CafeteriaServiceTest`: 20

Latest JaCoCo root totals reported:

- Instructions: 55%
- Branches: 70%

The complete report addendum is included in `../Submission_Documents/Cafeteria_Execution_Results.pdf`. After running Maven locally, the generated HTML report is at `target/site/jacoco/index.html`; Surefire results are in `target/surefire-reports/`.

## Known limitations

- Payment is simulated; no external payment gateway is connected.
- The active cart is session-only and is not restored after restarting the application.
- The five-minute cancellation window uses the order creation timestamp; test fixtures can adjust order age for testing.
- The demo accounts and sample menu/order data are for academic demonstration.
