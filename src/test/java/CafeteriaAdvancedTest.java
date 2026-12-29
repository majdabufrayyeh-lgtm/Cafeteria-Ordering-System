import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Additional boundary, lifecycle, and persistence tests")
class CafeteriaAdvancedTest {
    private CafeteriaService service;

    @BeforeEach
    void setUp() { service = RequirementsTest.shop(); }

    @AfterEach
    void tearDown() { service = null; }

    @ParameterizedTest(name = "cart quantity {0} returns {1}")
    @CsvSource({
        "0, Quantity must be 1–20",
        "1, Item added to cart",
        "20, Item added to cart",
        "21, Quantity must be 1–20"
    })
    void cartQuantityBoundaryValues(int quantity, String expected) {
        service.allMenuItems().stream().filter(item -> item.id == 1).findFirst().orElseThrow().stock = 20;
        assertEquals(expected, service.addToCart(1, quantity));
    }

    @ParameterizedTest(name = "rating {0} returns {1}")
    @CsvSource({
        "0, Rating must be 1–5",
        "1, Thank you for your rating",
        "5, Thank you for your rating",
        "6, Rating must be 1–5"
    })
    void ratingBoundaryValues(int rating, String expected) {
        service.login("admin@mail.com", "Admin@123");
        service.updateOrderStatus(501, "PREPARING", 10);
        service.updateOrderStatus(501, "READY", 0);
        service.updateOrderStatus(501, "COMPLETED", 0);
        service.login("sara@mail.com", "Pass@123");
        assertEquals(expected, service.rateCompletedOrder(501, rating));
    }

    @Test
    void registrationActivatesNewlyCreatedAccount() {
        assertEquals("Registration successful", service.register("New Customer", "new@mail.com", "Secure1"));
        assertEquals("new@mail.com", service.getSignedInEmail());
        assertEquals("Login successful", service.login("new@mail.com", "Secure1"));
    }

    @Test
    void salesReportAcceptsOneAndThirtyOneDaysButRejectsThirtyTwo() {
        service.login("admin@mail.com", "Admin@123");
        LocalDate today = LocalDate.now();
        assertDoesNotThrow(() -> service.viewSalesReport(today, today));
        assertDoesNotThrow(() -> service.viewSalesReport(today.minusDays(30), today));
        assertThrows(IllegalArgumentException.class,
                () -> service.viewSalesReport(today.minusDays(31), today));
    }


    @Test
    void registrationRejectsMalformedEmail() {
        assertEquals("Invalid email format", service.register("Customer", "not-an-email", "Secure1"));
    }

    @Test
    void cartRejectsMoreThanFiftyDistinctItems() {
        service.login("admin@mail.com", "Admin@123");
        for (int i = 1; i <= 48; i++) {
            assertEquals("Item added", service.addMenuItem("Extra Item " + i, 1.00));
        }
        assertEquals("Stock updated", service.updateItemStock(3, 5));
        service.login("sara@mail.com", "Pass@123");
        for (int id = 1; id <= 50; id++) {
            assertEquals("Item added to cart", service.addToCart(id, 1));
        }
        assertEquals("Cart can contain at most 50 distinct items", service.addToCart(51, 1));
    }

    @Test
    void cancellingOrderRestoresReservedStock() {
        int before = service.allMenuItems().stream().filter(m -> m.id == 1).findFirst().orElseThrow().stock;
        service.addToCart(1, 2);
        service.placeOrder("Pickup");
        assertEquals(before - 2, service.allMenuItems().stream().filter(m -> m.id == 1).findFirst().orElseThrow().stock);
        assertEquals("Order cancelled successfully", service.cancelOrder(502));
        assertEquals(before, service.allMenuItems().stream().filter(m -> m.id == 1).findFirst().orElseThrow().stock);
    }

    @Test
    void databaseRestoresUsersMenuAndOrders(@TempDir Path tempDir) throws Exception {
        Path dbFile = tempDir.resolve("cafeteria-test.db");
        try (CafeteriaDatabase db = new CafeteriaDatabase(dbFile.toString())) {
            service.register("Persistent User", "persist@mail.com", "Pass123");
            service.addToCart(1, 1);
            service.placeOrder("Pickup");
            db.sync(service);
        }
        CafeteriaService restored = RequirementsTest.shop();
        try (CafeteriaDatabase db = new CafeteriaDatabase(dbFile.toString())) {
            db.loadInto(restored);
            assertAll(
                () -> assertEquals("Login successful", restored.login("persist@mail.com", "Pass123")),
                () -> assertTrue(restored.viewOrderHistory(20).stream().anyMatch(o -> o.id >= 502)),
                () -> assertTrue(restored.allMenuItems().stream().anyMatch(m -> m.name.equals("Chicken Sandwich")))
            );
        }
    }
}
