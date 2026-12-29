# Student checklist — Cafeteria Ordering System

The project source, R1–R20 test design, runnable JAR, and latest automated test/coverage evidence are packaged. Finish the team-specific evidence below before submitting.

## Run the project

Use JDK 17 or newer and Maven. From the project root run:

```bash
mvn clean package
java -jar dist/CafeteriaOrderingSystem.jar
```

The build has been verified with JDK 17. Surefire recorded 340 passing tests and one intentionally skipped test out of 341. JaCoCo recorded 58.84% instructions, 70.54% branches, and 81.70% lines. The skipped test is the real payment gateway case; this project uses simulated payments.

## Manual demonstration

Use the demo customer `sara@mail.com` / `Pass@123` and admin `admin@mail.com` / `Admin@123`. Demonstrate registration/login, menu browsing/search, cart add/update/remove, Pickup and Dine-in ordering, order history/cancellation, simulated payment, admin menu and order actions, rating, discounts, password change, and sales reporting. Record observed behavior and capture screenshots if your instructor requests them. The Swing UI has not been covered by headless automated tests.

## Team submission items

1. Add the actual names of all team members and the course details to the cover page.
2. Add the team's real GitHub repository URL and confirm all members and the instructor can access it.
3. Include actual application screenshots if they are part of the course rubric.
4. Keep the editable DOCX, combined final PDF, source, JAR, and test/coverage evidence together in the final handoff.

## Known limitations

Payment is simulated; no external gateway is integrated. The shopping cart exists only for the current session and is cleared when the app closes. The runtime SQLite database is created on first launch and is not pre-populated as a database file in this archive.
