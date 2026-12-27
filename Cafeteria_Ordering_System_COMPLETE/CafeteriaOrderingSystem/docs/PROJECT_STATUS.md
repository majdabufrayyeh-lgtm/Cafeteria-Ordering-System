# Cafeteria Ordering System — Delivery Status

## Included in this package

- Java Swing desktop interface (`CafeteriaApp.java`).
- Service/business logic for the R1–R20 operations (`CafeteriaService.java`).
- SQLite persistence (`CafeteriaDatabase.java`).
- JUnit 5 test classes and Maven/JaCoCo configuration.
- Requirements and test-design report for R1–R20, plus a separate execution-results addendum in the submission documents folder.

## Latest execution results supplied by the student

The latest local `mvn clean verify` run was reported as successful:

- `CafeteriaAdvancedTest`: 14 tests passed.
- `CafeteriaCoverageTest`: 13 tests passed.
- `CafeteriaServiceTest`: 20 tests passed.
- Total: 47 tests, 0 failures, 0 errors, 0 skipped.
- JaCoCo root instruction coverage: 55%.
- JaCoCo root branch coverage: 70%.

These are the values from the latest reported local run; rerunning Maven may produce different values if source code changes.

## Remaining submission evidence to collect

- Capture screenshots of the application running, including a customer workflow and an admin workflow.
- Capture evidence of the SQLite-backed data being saved/loaded if the instructor requires database evidence.
- Add the team's actual GitHub repository URL and confirm collaborators have access.
- Confirm team/student names and course details on the report cover before submission.

## Known limitations

- Payment is simulated; no external payment gateway is connected.
- The active cart is session-only and is cleared when the application closes.
- Demo accounts and sample data are intended for academic demonstration only.
