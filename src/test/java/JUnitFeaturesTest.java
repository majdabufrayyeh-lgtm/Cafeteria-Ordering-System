import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.time.Duration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/** Demonstrates JUnit 5 features not used elsewhere, for the presentation. */
class JUnitFeaturesTest {
    private static CafeteriaService shared;

    @BeforeAll static void startOnce() { shared = new CafeteriaService(); }

    @AfterAll static void stopOnce() { shared = null; }

    @Test @Tag("smoke") void demoAccountsCanSignIn() {
        assertAll(
            () -> assertEquals("Login successful", shared.login("sara@mail.com", "Pass@123")),
            () -> assertEquals("Login successful", shared.login("admin@mail.com", "Admin@123")));
    }

    @RepeatedTest(3) void discountCalculationIsStable() {
        assertEquals("Discount: 2.00, Total: 18.00 JOD", shared.calculateTotalWithDiscount(20));
    }

    @Test @Timeout(5) void loginFinishesQuickly() {
        Assertions.assertTimeout(Duration.ofSeconds(5), () -> shared.login("sara@mail.com", "Pass@123"));
    }

    @Test void runsOnlyWhenMenuIsSeeded() {
        assumeTrue(!shared.allMenuItems().isEmpty());
        assertTrue(shared.listMenu(50).size() > 0);
    }

    @Test @Disabled("Payment gateway is simulated in this project") void realPaymentGateway() { }
}
