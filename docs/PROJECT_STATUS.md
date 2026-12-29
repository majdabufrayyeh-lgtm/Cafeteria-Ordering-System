# Cafeteria Ordering System — Delivery Status

## Included

This package contains the Java Swing application, SQLite persistence, service classes, Maven configuration, JUnit 5 tests, JaCoCo evidence, the R1–R20 requirements/test-design report, and the measured execution-results addendum. The project also includes a runnable JAR and a student completion checklist.

## Verified build

The final merged source was built with `mvn clean package` on JDK 17. Surefire counted 341 test cases. Of these, 340 passed, none failed, none errored, and one was skipped because real payment-gateway integration is outside the project scope. The 285 tests in `RequirementsTest` cover the test IDs for R1–R20.

JaCoCo 0.8.12 measured 58.84% instruction coverage, 70.54% branch coverage, and 81.70% line coverage for the whole Java project. The generated HTML/XML/CSV reports and raw Surefire reports are included under `evidence/`.

## Still to finish for academic submission

- Add the team's actual names and GitHub repository URL.
- Capture screenshots of customer and admin workflows in the running desktop application, if required by the instructor.
- Complete a manual walkthrough of the Swing interface; GUI interaction is not covered by the headless JUnit run.
- Confirm course-specific cover-page details and any additional submission format requirements.

## Known limits

Payment is simulated; there is no external payment gateway. The active cart is session-only and is cleared when the application closes. Demo accounts and sample data are for academic use only.
